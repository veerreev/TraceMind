package com.tracemind.inventory.dto.response;

import java.util.UUID;

public record ProductResponse(
        UUID productId,
        String name,
        long unitPriceMinor,
        String currency,
        boolean active
) {
}
