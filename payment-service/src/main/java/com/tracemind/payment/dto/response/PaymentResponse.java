
package com.tracemind.payment.dto.response;

import com.tracemind.payment.entity.PaymentStatus;

import java.time.Instant;
import java.util.UUID;

public class PaymentResponse {

    private UUID paymentId;

    private UUID orderId;

    private PaymentStatus status;

    private Long amountMinor;

    private String currency;

    private String failureCode;

    private String failureMessage;

    private Instant processedAt;

    public PaymentResponse(
            UUID paymentId,
            UUID orderId,
            PaymentStatus status,
            Long amountMinor,
            String currency,
            String failureCode,
            String failureMessage,
            Instant processedAt
    ) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.status = status;
        this.amountMinor = amountMinor;
        this.currency = currency;
        this.failureCode = failureCode;
        this.failureMessage = failureMessage;
        this.processedAt = processedAt;
    }

    public UUID getPaymentId() {
        return paymentId;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public Long getAmountMinor() {
        return amountMinor;
    }

    public String getCurrency() {
        return currency;
    }

    public String getFailureCode() {
        return failureCode;
    }

    public String getFailureMessage() {
        return failureMessage;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }
}
