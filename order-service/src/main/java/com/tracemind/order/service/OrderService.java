package com.tracemind.order.service;

import com.tracemind.order.client.InventoryClient;
import com.tracemind.order.client.PaymentClient;
import com.tracemind.order.dto.request.CreateOrderRequest;
import com.tracemind.order.dto.request.OrderItemRequest;
import com.tracemind.order.dto.response.OrderItemResponse;
import com.tracemind.order.dto.response.OrderResponse;
import com.tracemind.order.entity.OrderEntity;
import com.tracemind.order.entity.OrderItem;
import com.tracemind.order.entity.OrderStatus;
import com.tracemind.order.exception.OrderExceptions.CurrencyMismatch;
import com.tracemind.order.exception.OrderExceptions.DependencyBusinessFailure;
import com.tracemind.order.exception.OrderExceptions.DependencyError;
import com.tracemind.order.exception.OrderExceptions.DependencyTimeout;
import com.tracemind.order.exception.OrderExceptions.DependencyUnavailable;
import com.tracemind.order.exception.OrderExceptions.IdempotencyConflict;
import com.tracemind.order.exception.OrderExceptions.InsufficientStock;
import com.tracemind.order.exception.OrderExceptions.OrderNotFound;
import com.tracemind.order.exception.OrderExceptions.UnsupportedPaymentMethod;
import com.tracemind.order.exception.OrderExceptions.ValidationFailure;
import com.tracemind.order.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final PaymentClient paymentClient;
    private final ReentrantLock idempotencyLock = new ReentrantLock();

    public OrderService(OrderRepository orderRepository, InventoryClient inventoryClient,
                        PaymentClient paymentClient) {
        this.orderRepository = orderRepository;
        this.inventoryClient = inventoryClient;
        this.paymentClient = paymentClient;
    }

    public OrderResponse create(String idempotencyKey, CreateOrderRequest request) {
        validateRequest(idempotencyKey, request);
        String fingerprint = OrderFingerprint.sha256(request);

        idempotencyLock.lock();
        try {
            OrderEntity existing = orderRepository.findByIdempotencyKey(idempotencyKey).orElse(null);
            if (existing != null) {
                if (!existing.getRequestFingerprint().equals(fingerprint)) {
                    throw new IdempotencyConflict();
                }
                return toResponse(existing);
            }

            Pricing pricing = priceItems(request);
            UUID orderId = UUID.randomUUID();
            OrderEntity order = new OrderEntity(orderId, request.customerId(), idempotencyKey, fingerprint);
            for (PricedItem item : pricing.items()) {
                order.addItem(item.request().productId(), item.request().quantity(),
                        item.unitPriceMinor(), item.currency(), item.lineTotalMinor());
            }
            order.setPricing(pricing.currency(), pricing.totalMinor());
            orderRepository.save(order);

            String reservationKey = orderId + ":reservation";
            InventoryClient.Reservation reservation;
            try {
                reservation = inventoryClient.reserve(orderId, request.items(), reservationKey);
            } catch (DependencyBusinessFailure exception) {
                if ("INSUFFICIENT_STOCK".equals(exception.code())) {
                    order.setStatus(OrderStatus.REJECTED, "INVENTORY_REJECTED");
                    orderRepository.save(order);
                    throw new InsufficientStock();
                }
                throw exception;
            } catch (RuntimeException exception) {
                order.setStatus(OrderStatus.PENDING, "INVENTORY_OUTCOME_UNKNOWN");
                orderRepository.save(order);
                throw exception;
            }
            order.setReservation(reservation.reservationId(), reservationKey);
            orderRepository.save(order);

            String paymentKey = orderId + ":payment";
            PaymentClient.PaymentResponse payment;
            try {
                payment = paymentClient.process(new PaymentClient.PaymentRequest(
                        orderId, request.customerId(), pricing.totalMinor(), pricing.currency(), request.paymentMethod()), paymentKey);
            } catch (DependencyTimeout exception) {
                order.setStatus(OrderStatus.PAYMENT_OUTCOME_UNKNOWN, "PAYMENT_OUTCOME_UNKNOWN");
                order.setCompensationState("INVENTORY_RESERVED_PAYMENT_UNKNOWN");
                orderRepository.save(order);
                throw exception;
            } catch (RuntimeException exception) {
                order.setStatus(OrderStatus.PENDING, "PAYMENT_OUTCOME_UNKNOWN");
                order.setCompensationState("INVENTORY_RESERVED_PAYMENT_ERROR");
                orderRepository.save(order);
                throw exception;
            }

            order.setPayment(payment.paymentId(), paymentKey);
            if ("DECLINED".equals(payment.status())) {
                order.setStatus(OrderStatus.PAYMENT_FAILED, "PAYMENT_DECLINED");
                releaseWithBoundedRetry(order, reservation.reservationId());
                orderRepository.save(order);
                return toResponse(order);
            }
            if (!"SUCCEEDED".equals(payment.status())) {
                order.setStatus(OrderStatus.PAYMENT_OUTCOME_UNKNOWN, "PAYMENT_OUTCOME_UNKNOWN");
                order.setCompensationState("PAYMENT_RESPONSE_UNUSABLE");
                orderRepository.save(order);
                throw new DependencyError("Payment Service returned an unusable response.");
            }

            boolean committed = commitWithBoundedRetry(reservation.reservationId());
            if (!committed) {
                order.setStatus(OrderStatus.PENDING, "COMMIT_PENDING");
                order.setCompensationState("COMMIT_PENDING");
                orderRepository.save(order);
                return toResponse(order);
            }
            order.setStatus(OrderStatus.CONFIRMED, "CONFIRMED");
            order.setCompensationState("NONE");
            orderRepository.save(order);
            return toResponse(order);
        } finally {
            idempotencyLock.unlock();
        }
    }

    public OrderResponse get(UUID orderId) {
        return orderRepository.findById(orderId).map(this::toResponse).orElseThrow(OrderNotFound::new);
    }

    private Pricing priceItems(CreateOrderRequest request) {
        String currency = null;
        long total = 0;
        List<PricedItem> priced = new java.util.ArrayList<>();
        for (OrderItemRequest item : request.items()) {
            InventoryClient.Product product = inventoryClient.getProduct(item.productId());
            if (!product.active()) {
                throw new DependencyBusinessFailure(409, "PRODUCT_INACTIVE", "Product is inactive.");
            }
            if (currency == null) {
                currency = product.currency();
            } else if (!currency.equals(product.currency())) {
                throw new CurrencyMismatch();
            }
            long lineTotal;
            try {
                lineTotal = Math.multiplyExact(product.unitPriceMinor(), (long) item.quantity());
                total = Math.addExact(total, lineTotal);
            } catch (ArithmeticException exception) {
                throw new ValidationFailure("Order amount exceeds the supported integer range.");
            }
            priced.add(new PricedItem(item, product.unitPriceMinor(), product.currency(), lineTotal));
        }
        return new Pricing(priced, currency, total);
    }

    private boolean commitWithBoundedRetry(UUID reservationId) {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                InventoryClient.Reservation response = inventoryClient.commit(reservationId);
                if (response != null && "COMMITTED".equals(response.status())) {
                    return true;
                }
            } catch (RuntimeException ignored) {
                // Persist COMMIT_PENDING and let manual recovery use the same idempotent operation.
            }
        }
        return false;
    }

    private void releaseWithBoundedRetry(OrderEntity order, UUID reservationId) {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                InventoryClient.Reservation response = inventoryClient.release(reservationId);
                if (response != null && "RELEASED".equals(response.status())) {
                    order.setCompensationState("RELEASED");
                    return;
                }
            } catch (RuntimeException ignored) {
                // Preserve the failure and require manual recovery after bounded retries.
            }
        }
        order.setCompensationState("RELEASE_PENDING_MANUAL_RECOVERY");
    }

    private void validateRequest(String idempotencyKey, CreateOrderRequest request) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new ValidationFailure("Idempotency-Key is required.");
        }
        if (!"SIMULATED".equals(request.paymentMethod())) {
            throw new UnsupportedPaymentMethod();
        }
        Set<UUID> ids = new HashSet<>();
        request.items().forEach(item -> {
            if (!ids.add(item.productId())) {
                throw new ValidationFailure("A product may appear only once in an order.");
            }
        });
    }

    private OrderResponse toResponse(OrderEntity order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(this::toItemResponse).toList();
        return new OrderResponse(order.getOrderId(), order.getCustomerId(), order.getStatus(), items,
                order.getTotalAmountMinor(), order.getCurrency(), order.getPaymentId(),
                order.getReservationId(), order.getCreatedAt());
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(item.getProductId(), item.getQuantity(), item.getUnitPriceMinor(),
                item.getCurrency(), item.getLineTotalMinor());
    }

    private record PricedItem(OrderItemRequest request, long unitPriceMinor, String currency, long lineTotalMinor) {
    }

    private record Pricing(List<PricedItem> items, String currency, long totalMinor) {
    }
}
