package com.tracemind.inventory.dto.response;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String code,
        String message,
        List<ErrorDetail> details,
        String requestId
) {
    public record ErrorDetail(String field, String issue) {
    }
}
