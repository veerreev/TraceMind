package com.tracemind.inventory.dto.response;

import com.tracemind.inventory.entity.ReservationStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ReservationResponse(
        UUID reservationId,
        UUID orderId,
        ReservationStatus status,
        List<ReservationItemResponse> items,
        Instant createdAt,
        Instant committedAt,
        Instant releasedAt
) {
}
