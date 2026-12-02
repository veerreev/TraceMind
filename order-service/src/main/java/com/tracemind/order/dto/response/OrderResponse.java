package com.tracemind.order.dto.response;

import com.tracemind.order.entity.OrderStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID orderId,
        UUID customerId,
        OrderStatus status,
        List<OrderItemResponse> items,
        long totalAmountMinor,
        String currency,
        UUID paymentId,
        UUID reservationId,
        Instant createdAt
) {
}
