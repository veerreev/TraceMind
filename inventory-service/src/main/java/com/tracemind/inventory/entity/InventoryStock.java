package com.tracemind.inventory.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inventory_stock")
public class InventoryStock {

    @Id
    @Column(name = "product_id", nullable = false, updatable = false)
    private UUID productId;

    @Column(name = "available_quantity", nullable = false)
    private int availableQuantity;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected InventoryStock() {
    }

    public InventoryStock(UUID productId, int availableQuantity) {
        this.productId = productId;
        this.availableQuantity = availableQuantity;
        this.updatedAt = Instant.now();
    }

    public UUID getProductId() { return productId; }
    public int getAvailableQuantity() { return availableQuantity; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void deduct(int quantity) {
        availableQuantity -= quantity;
        updatedAt = Instant.now();
    }

    public void release(int quantity) {
        availableQuantity += quantity;
        updatedAt = Instant.now();
    }
}
