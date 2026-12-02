package com.tracemind.inventory.service;

import com.tracemind.inventory.dto.request.ReservationItemRequest;
import com.tracemind.inventory.dto.request.ReservationRequest;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.stream.Collectors;

public final class ReservationFingerprint {

    private ReservationFingerprint() {
    }

    public static String sha256(ReservationRequest request) {
        String canonical = request.orderId() + "|" + request.items().stream()
                .sorted(Comparator.comparing(ReservationItemRequest::productId))
                .map(item -> item.productId() + ":" + item.quantity())
                .collect(Collectors.joining(","));
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256")
                            .digest(canonical.getBytes(StandardCharsets.UTF_8))
            );
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable.", exception);
        }
    }
}
