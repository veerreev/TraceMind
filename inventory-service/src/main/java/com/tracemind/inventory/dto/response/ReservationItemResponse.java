package com.tracemind.inventory.dto.response;

import java.util.UUID;

public record ReservationItemResponse(UUID productId, int quantity) {
}
