package com.tracemind.inventory.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record ReservationItemRequest(
        @NotNull UUID productId,
        @Positive int quantity
) {
}
