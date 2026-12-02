package com.tracemind.inventory.service;

import com.tracemind.inventory.dto.request.ReservationItemRequest;
import com.tracemind.inventory.dto.request.ReservationRequest;
import com.tracemind.inventory.dto.response.ProductResponse;
import com.tracemind.inventory.dto.response.ReservationItemResponse;
import com.tracemind.inventory.dto.response.ReservationResponse;
import com.tracemind.inventory.entity.InventoryStock;
import com.tracemind.inventory.entity.Product;
import com.tracemind.inventory.entity.Reservation;
import com.tracemind.inventory.entity.ReservationStatus;
import com.tracemind.inventory.exception.InventoryExceptions.DuplicateProduct;
import com.tracemind.inventory.exception.InventoryExceptions.IdempotencyConflict;
import com.tracemind.inventory.exception.InventoryExceptions.InsufficientStock;
import com.tracemind.inventory.exception.InventoryExceptions.ProductInactive;
import com.tracemind.inventory.exception.InventoryExceptions.ProductNotFound;
import com.tracemind.inventory.exception.InventoryExceptions.ReservationNotCommitable;
import com.tracemind.inventory.exception.InventoryExceptions.ReservationNotFound;
import com.tracemind.inventory.exception.InventoryExceptions.ReservationNotReleasable;
import com.tracemind.inventory.repository.InventoryStockRepository;
import com.tracemind.inventory.repository.ProductRepository;
import com.tracemind.inventory.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    private final ProductRepository productRepository;
    private final InventoryStockRepository stockRepository;
    private final ReservationRepository reservationRepository;
    private final ReentrantLock reservationIdempotencyLock = new ReentrantLock();

    public InventoryService(ProductRepository productRepository,
                            InventoryStockRepository stockRepository,
                            ReservationRepository reservationRepository) {
        this.productRepository = productRepository;
        this.stockRepository = stockRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(UUID productId) {
        Product product = productRepository.findById(productId).orElseThrow(ProductNotFound::new);
        if (!product.isActive()) {
            throw new ProductInactive();
        }
        return new ProductResponse(product.getProductId(), product.getName(),
                product.getUnitPriceMinor(), product.getCurrency(), product.isActive());
    }

    @Transactional
    public ReservationResponse reserve(String idempotencyKey, ReservationRequest request) {
        validateItems(request.items());
        String fingerprint = ReservationFingerprint.sha256(request);

        reservationIdempotencyLock.lock();
        try {
            Reservation existing = reservationRepository.findByIdempotencyKey(idempotencyKey).orElse(null);
            if (existing != null) {
                if (!existing.getRequestFingerprint().equals(fingerprint)) {
                    throw new IdempotencyConflict();
                }
                return toResponse(existing);
            }

            Map<UUID, Integer> quantities = request.items().stream()
                    .collect(Collectors.toMap(ReservationItemRequest::productId,
                            ReservationItemRequest::quantity));
            List<UUID> productIds = quantities.keySet().stream().sorted().toList();
            List<Product> products = productRepository.findAllById(productIds);
            Map<UUID, Product> productById = products.stream()
                    .collect(Collectors.toMap(Product::getProductId, Function.identity()));
            if (productById.size() != productIds.size()) {
                throw new ProductNotFound();
            }
            if (productById.values().stream().anyMatch(product -> !product.isActive())) {
                throw new ProductInactive();
            }

            List<InventoryStock> stocks = stockRepository.findAllByProductIdsForUpdate(productIds);
            Map<UUID, InventoryStock> stockByProduct = stocks.stream()
                    .collect(Collectors.toMap(InventoryStock::getProductId, Function.identity()));
            if (stockByProduct.size() != productIds.size()
                    || quantities.entrySet().stream().anyMatch(entry ->
                    stockByProduct.get(entry.getKey()).getAvailableQuantity() < entry.getValue())) {
                throw new InsufficientStock();
            }

            Reservation reservation = new Reservation(request.orderId(), idempotencyKey, fingerprint);
            for (UUID productId : productIds) {
                int quantity = quantities.get(productId);
                stockByProduct.get(productId).deduct(quantity);
                reservation.addItem(productId, quantity);
            }
            return toResponse(reservationRepository.save(reservation));
        } finally {
            reservationIdempotencyLock.unlock();
        }
    }

    @Transactional
    public ReservationResponse commit(UUID reservationId) {
        Reservation reservation = reservationRepository.findByIdForUpdate(reservationId)
                .orElseThrow(ReservationNotFound::new);
        if (reservation.getStatus() == ReservationStatus.COMMITTED) {
            return toResponse(reservation);
        }
        if (reservation.getStatus() == ReservationStatus.RELEASED) {
            throw new ReservationNotCommitable();
        }
        reservation.commit();
        return toResponse(reservation);
    }

    @Transactional
    public ReservationResponse release(UUID reservationId) {
        Reservation reservation = reservationRepository.findByIdForUpdate(reservationId)
                .orElseThrow(ReservationNotFound::new);
        if (reservation.getStatus() == ReservationStatus.RELEASED) {
            return toResponse(reservation);
        }
        if (reservation.getStatus() == ReservationStatus.COMMITTED) {
            throw new ReservationNotReleasable();
        }

        Map<UUID, Integer> quantities = reservation.getItems().stream()
                .collect(Collectors.toMap(item -> item.getProductId(), item -> item.getQuantity()));
        List<UUID> productIds = quantities.keySet().stream().sorted().toList();
        List<InventoryStock> stocks = stockRepository.findAllByProductIdsForUpdate(productIds);
        Map<UUID, InventoryStock> stockByProduct = stocks.stream()
                .collect(Collectors.toMap(InventoryStock::getProductId, Function.identity()));
        if (stockByProduct.size() != productIds.size()) {
            throw new ProductNotFound();
        }
        quantities.forEach((productId, quantity) -> stockByProduct.get(productId).release(quantity));
        reservation.release();
        return toResponse(reservation);
    }

    private void validateItems(List<ReservationItemRequest> items) {
        Set<UUID> productIds = new HashSet<>();
        for (ReservationItemRequest item : items) {
            if (!productIds.add(item.productId())) {
                throw new DuplicateProduct();
            }
        }
    }

    private ReservationResponse toResponse(Reservation reservation) {
        List<ReservationItemResponse> items = reservation.getItems().stream()
                .map(item -> new ReservationItemResponse(item.getProductId(), item.getQuantity()))
                .toList();
        return new ReservationResponse(reservation.getReservationId(), reservation.getOrderId(),
                reservation.getStatus(), items, reservation.getCreatedAt(),
                reservation.getCommittedAt(), reservation.getReleasedAt());
    }
}
