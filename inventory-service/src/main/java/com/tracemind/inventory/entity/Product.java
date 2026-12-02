package com.tracemind.inventory.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @Column(name = "product_id", nullable = false, updatable = false)
    private UUID productId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "unit_price_minor", nullable = false)
    private long unitPriceMinor;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false)
    private boolean active;

    protected Product() {
    }

    public Product(UUID productId, String name, long unitPriceMinor, String currency, boolean active) {
        this.productId = productId;
        this.name = name;
        this.unitPriceMinor = unitPriceMinor;
        this.currency = currency;
        this.active = active;
    }

    public UUID getProductId() { return productId; }
    public String getName() { return name; }
    public long getUnitPriceMinor() { return unitPriceMinor; }
    public String getCurrency() { return currency; }
    public boolean isActive() { return active; }
}
