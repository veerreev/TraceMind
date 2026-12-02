package com.tracemind.inventory.service;

import com.tracemind.inventory.dto.request.ReservationItemRequest;
import com.tracemind.inventory.dto.request.ReservationRequest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class ReservationFingerprintTest {

    private static final UUID ORDER_ID = UUID.fromString("1b72cb34-ff0c-48f4-bd57-b45d0c9a4a21");
    private static final UUID PRODUCT_A = UUID.fromString("a6b0a15c-8c9d-4b67-9c4d-8a54e4a03c17");
    private static final UUID PRODUCT_B = UUID.fromString("b7c1b26d-9d0e-4c78-8d5e-9b65f5b14d28");

    @Test
    void fingerprintIsIndependentOfItemOrder() {
        ReservationRequest first = new ReservationRequest(ORDER_ID, List.of(
                new ReservationItemRequest(PRODUCT_A, 2),
                new ReservationItemRequest(PRODUCT_B, 1)));
        ReservationRequest second = new ReservationRequest(ORDER_ID, List.of(
                new ReservationItemRequest(PRODUCT_B, 1),
                new ReservationItemRequest(PRODUCT_A, 2)));

        assertEquals(ReservationFingerprint.sha256(first), ReservationFingerprint.sha256(second));
    }

    @Test
    void fingerprintChangesWhenQuantityChanges() {
        ReservationRequest first = new ReservationRequest(ORDER_ID,
                List.of(new ReservationItemRequest(PRODUCT_A, 2)));
        ReservationRequest second = new ReservationRequest(ORDER_ID,
                List.of(new ReservationItemRequest(PRODUCT_A, 3)));

        assertNotEquals(ReservationFingerprint.sha256(first), ReservationFingerprint.sha256(second));
    }
}
