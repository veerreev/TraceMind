package com.tracemind.order.service;

import com.tracemind.order.dto.request.CreateOrderRequest;
import com.tracemind.order.dto.request.OrderItemRequest;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.stream.Collectors;

public final class OrderFingerprint {

    private OrderFingerprint() {
    }

    public static String sha256(CreateOrderRequest request) {
        String canonical = request.customerId() + "|" + request.paymentMethod() + "|"
                + request.items().stream()
                .sorted(Comparator.comparing(OrderItemRequest::productId))
                .map(item -> item.productId() + ":" + item.quantity())
                .collect(Collectors.joining(","));
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(canonical.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable.", exception);
        }
    }
}
