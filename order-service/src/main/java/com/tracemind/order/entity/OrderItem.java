package com.tracemind.order.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderEntity order;

    @Column(name = "product_id", nullable = false, updatable = false)
    private UUID productId;

    @Column(nullable = false, updatable = false)
    private int quantity;

    @Column(name = "unit_price_minor", nullable = false, updatable = false)
    private long unitPriceMinor;

    @Column(nullable = false, length = 3, updatable = false)
    private String currency;

    @Column(name = "line_total_minor", nullable = false, updatable = false)
    private long lineTotalMinor;

    protected OrderItem() {
    }

    public OrderItem(OrderEntity order, UUID productId, int quantity, long unitPriceMinor,
                     String currency, long lineTotalMinor) {
        this.order = order;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPriceMinor = unitPriceMinor;
        this.currency = currency;
        this.lineTotalMinor = lineTotalMinor;
    }

    public UUID getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public long getUnitPriceMinor() { return unitPriceMinor; }
    public String getCurrency() { return currency; }
    public long getLineTotalMinor() { return lineTotalMinor; }
}
