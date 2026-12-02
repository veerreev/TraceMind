package com.tracemind.order.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders", uniqueConstraints = {
        @UniqueConstraint(name = "uk_orders_idempotency_key", columnNames = "idempotency_key")
})
public class OrderEntity {

    @Id
    @Column(name = "order_id", nullable = false, updatable = false)
    private UUID orderId;

    @Column(name = "customer_id", nullable = false, updatable = false)
    private UUID customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private OrderStatus status;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "total_amount_minor", nullable = false)
    private long totalAmountMinor;

    @Column(name = "payment_id")
    private UUID paymentId;

    @Column(name = "reservation_id")
    private UUID reservationId;

    @Column(name = "idempotency_key", nullable = false, updatable = false, length = 255)
    private String idempotencyKey;

    @Column(name = "request_fingerprint", nullable = false, updatable = false, length = 64)
    private String requestFingerprint;

    @Column(name = "payment_idempotency_key", length = 255)
    private String paymentIdempotencyKey;

    @Column(name = "reservation_idempotency_key", length = 255)
    private String reservationIdempotencyKey;

    @Column(name = "workflow_state", nullable = false, length = 50)
    private String workflowState;

    @Column(name = "compensation_state", nullable = false, length = 50)
    private String compensationState;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderItem> items = new ArrayList<>();

    protected OrderEntity() {
    }

    public OrderEntity(UUID orderId, UUID customerId, String idempotencyKey, String requestFingerprint) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.idempotencyKey = idempotencyKey;
        this.requestFingerprint = requestFingerprint;
        this.status = OrderStatus.PENDING;
        this.workflowState = "CREATED";
        this.compensationState = "NONE";
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void addItem(UUID productId, int quantity, long unitPriceMinor, String currency, long lineTotalMinor) {
        items.add(new OrderItem(this, productId, quantity, unitPriceMinor, currency, lineTotalMinor));
    }

    public void setPricing(String currency, long totalAmountMinor) {
        this.currency = currency;
        this.totalAmountMinor = totalAmountMinor;
        touch();
    }

    public void setReservation(UUID reservationId, String key) {
        this.reservationId = reservationId;
        this.reservationIdempotencyKey = key;
        this.workflowState = "INVENTORY_RESERVED";
        touch();
    }

    public void setPayment(UUID paymentId, String key) {
        this.paymentId = paymentId;
        this.paymentIdempotencyKey = key;
        touch();
    }

    public void setStatus(OrderStatus status, String workflowState) {
        this.status = status;
        this.workflowState = workflowState;
        touch();
    }

    public void setCompensationState(String compensationState) {
        this.compensationState = compensationState;
        touch();
    }

    private void touch() { updatedAt = Instant.now(); }

    public UUID getOrderId() { return orderId; }
    public UUID getCustomerId() { return customerId; }
    public OrderStatus getStatus() { return status; }
    public String getCurrency() { return currency; }
    public long getTotalAmountMinor() { return totalAmountMinor; }
    public UUID getPaymentId() { return paymentId; }
    public UUID getReservationId() { return reservationId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getRequestFingerprint() { return requestFingerprint; }
    public String getWorkflowState() { return workflowState; }
    public String getCompensationState() { return compensationState; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public List<OrderItem> getItems() { return items; }
}
