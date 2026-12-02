package com.tracemind.order.service;

import com.tracemind.order.dto.request.CreateOrderRequest;
import com.tracemind.order.dto.request.OrderItemRequest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class OrderFingerprintTest {

    private static final UUID CUSTOMER_ID = UUID.fromString("f43c2d4e-8f4e-4c1a-9d6d-42e1fcbf52d2");
    private static final UUID PRODUCT_A = UUID.fromString("a6b0a15c-8c9d-4b67-9c4d-8a54e4a03c17");
    private static final UUID PRODUCT_B = UUID.fromString("b7c1b26d-9d0e-4c78-8d5e-9b65f5b14d28");

    @Test
    void fingerprintIsIndependentOfItemOrder() {
        CreateOrderRequest first = new CreateOrderRequest(CUSTOMER_ID,
                List.of(new OrderItemRequest(PRODUCT_A, 2), new OrderItemRequest(PRODUCT_B, 1)), "SIMULATED");
        CreateOrderRequest second = new CreateOrderRequest(CUSTOMER_ID,
                List.of(new OrderItemRequest(PRODUCT_B, 1), new OrderItemRequest(PRODUCT_A, 2)), "SIMULATED");

        assertEquals(OrderFingerprint.sha256(first), OrderFingerprint.sha256(second));
    }

    @Test
    void fingerprintChangesWhenPaymentMethodChanges() {
        CreateOrderRequest first = new CreateOrderRequest(CUSTOMER_ID,
                List.of(new OrderItemRequest(PRODUCT_A, 2)), "SIMULATED");
        CreateOrderRequest second = new CreateOrderRequest(CUSTOMER_ID,
                List.of(new OrderItemRequest(PRODUCT_A, 2)), "OTHER");

        assertNotEquals(OrderFingerprint.sha256(first), OrderFingerprint.sha256(second));
    }
}
