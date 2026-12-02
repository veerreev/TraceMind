package com.tracemind.inventory.controller;

import com.tracemind.inventory.dto.request.ReservationRequest;
import com.tracemind.inventory.dto.response.ProductResponse;
import com.tracemind.inventory.dto.response.ReservationResponse;
import com.tracemind.inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/internal/v1")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/products/{productId}")
    public ProductResponse getProduct(@PathVariable UUID productId) {
        return inventoryService.getProduct(productId);
    }

    @PostMapping("/inventory/reservations")
    public ResponseEntity<ReservationResponse> reserve(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody ReservationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inventoryService.reserve(idempotencyKey, request));
    }

    @PostMapping("/inventory/reservations/{reservationId}/commit")
    public ReservationResponse commit(@PathVariable UUID reservationId) {
        return inventoryService.commit(reservationId);
    }

    @DeleteMapping("/inventory/reservations/{reservationId}")
    public ReservationResponse release(@PathVariable UUID reservationId) {
        return inventoryService.release(reservationId);
    }
}
