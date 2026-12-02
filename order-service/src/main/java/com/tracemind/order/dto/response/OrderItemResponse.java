package com.tracemind.order.dto.response;

import java.util.UUID;

public record OrderItemResponse(UUID productId, int quantity, long unitPriceMinor,
                                String currency, long lineTotalMinor) {
}
