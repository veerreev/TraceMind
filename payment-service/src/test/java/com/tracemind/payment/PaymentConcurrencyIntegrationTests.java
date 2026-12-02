
package com.tracemind.payment;

import com.jayway.jsonpath.JsonPath;
import com.tracemind.payment.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentConcurrencyIntegrationTests {

    private static final String PAYMENT_ENDPOINT =
            "/internal/v1/payments";

    private static final String ORDER_ID =
            "1b72cb34-ff0c-48f4-bd57-b45d0c9a4a21";

    private static final String CUSTOMER_ID =
            "f43c2d4e-8f4e-4c1a-9d6d-42e1fcbf52d2";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PaymentRepository paymentRepository;

    @Test
    void concurrentRequestsWithSameIdempotencyKey_createOnlyOnePayment()
            throws Exception {

        String idempotencyKey = UUID.randomUUID().toString();

        ExecutorService executor = Executors.newFixedThreadPool(2);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        String requestBody = createRequestBody();

        Callable<MvcResult> request = () -> {
            ready.countDown();

            if (!start.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException(
                        "Timed out waiting for concurrent requests to start."
                );
            }

            return mockMvc.perform(post(PAYMENT_ENDPOINT)
                            .header("Idempotency-Key", idempotencyKey)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andReturn();
        };

        try {
            Future<MvcResult> firstFuture = executor.submit(request);
            Future<MvcResult> secondFuture = executor.submit(request);

            // Wait until both request threads are ready.
            assertTrue(
                    ready.await(5, TimeUnit.SECONDS),
                    "Both requests should be ready before execution."
            );

            // Release both requests at approximately the same time.
            start.countDown();

            MvcResult firstResult = firstFuture.get(15, TimeUnit.SECONDS);
            MvcResult secondResult = secondFuture.get(15, TimeUnit.SECONDS);

            // Both requests should succeed.
            assertEquals(201, firstResult.getResponse().getStatus());
            assertEquals(201, secondResult.getResponse().getStatus());

            // Both responses must contain the same payment ID.
            String firstPaymentId = JsonPath.read(
                    firstResult.getResponse().getContentAsString(),
                    "$.paymentId"
            );

            String secondPaymentId = JsonPath.read(
                    secondResult.getResponse().getContentAsString(),
                    "$.paymentId"
            );

            assertEquals(
                    firstPaymentId,
                    secondPaymentId,
                    "Concurrent retries must return the same payment."
            );

            // Verify that the payment exists in the database.
            var savedPayment = paymentRepository
                    .findByIdempotencyKey(idempotencyKey);

            assertTrue(
                    savedPayment.isPresent(),
                    "The payment should exist in the database."
            );

            assertEquals(
                    firstPaymentId,
                    savedPayment.get().getPaymentId().toString()
            );

        } finally {
            executor.shutdownNow();

            // Remove the test record after the requests have completed.
            paymentRepository.findByIdempotencyKey(idempotencyKey)
                    .ifPresent(paymentRepository::delete);
        }
    }

    private String createRequestBody() {
        return """
                {
                    "orderId": "%s",
                    "customerId": "%s",
                    "amountMinor": 2598,
                    "currency": "INR",
                    "paymentMethod": "SIMULATED"
                }
                """.formatted(ORDER_ID, CUSTOMER_ID);
    }

    @Test
    void concurrentRequestsWithSameIdempotencyKeyAndDifferentAmounts_oneSucceedsAndOtherConflicts()
            throws Exception {

        String idempotencyKey = UUID.randomUUID().toString();

        ExecutorService executor = Executors.newFixedThreadPool(2);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        Callable<MvcResult> firstRequest = () -> {
            ready.countDown();

            if (!start.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out waiting to start.");
            }

            return mockMvc.perform(post(PAYMENT_ENDPOINT)
                            .header("Idempotency-Key", idempotencyKey)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(createRequestBody(2598)))
                    .andReturn();
        };

        Callable<MvcResult> secondRequest = () -> {
            ready.countDown();

            if (!start.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out waiting to start.");
            }

            return mockMvc.perform(post(PAYMENT_ENDPOINT)
                            .header("Idempotency-Key", idempotencyKey)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(createRequestBody(3000)))
                    .andReturn();
        };

        try {
            Future<MvcResult> firstFuture = executor.submit(firstRequest);
            Future<MvcResult> secondFuture = executor.submit(secondRequest);

            assertTrue(
                    ready.await(5, TimeUnit.SECONDS),
                    "Both requests should be ready."
            );

            start.countDown();

            MvcResult firstResult = firstFuture.get(15, TimeUnit.SECONDS);
            MvcResult secondResult = secondFuture.get(15, TimeUnit.SECONDS);

            int firstStatus = firstResult.getResponse().getStatus();
            int secondStatus = secondResult.getResponse().getStatus();

            // Exactly one request must succeed and the other must conflict.
            assertTrue(
                    (firstStatus == 201 && secondStatus == 409)
                            || (firstStatus == 409 && secondStatus == 201),
                    "Expected one 201 response and one 409 response, but received "
                            + firstStatus + " and " + secondStatus
            );

            // Verify the conflicting response contains the correct error code.
            MvcResult conflictResult =
                    firstStatus == 409 ? firstResult : secondResult;

            String conflictBody =
                    conflictResult.getResponse().getContentAsString();

            assertEquals(
                    "IDEMPOTENCY_KEY_CONFLICT",
                    JsonPath.read(conflictBody, "$.code")
            );

            // Verify that only one payment exists for this idempotency key.
            var savedPayment =
                    paymentRepository.findByIdempotencyKey(idempotencyKey);

            assertTrue(
                    savedPayment.isPresent(),
                    "The successful payment should exist in the database."
            );

        } finally {
            start.countDown();
            executor.shutdownNow();

            paymentRepository.findByIdempotencyKey(idempotencyKey)
                    .ifPresent(paymentRepository::delete);
        }
    }

    private String createRequestBody(long amountMinor) {
        return """
            {
                "orderId": "%s",
                "customerId": "%s",
                "amountMinor": %d,
                "currency": "INR",
                "paymentMethod": "SIMULATED"
            }
            """.formatted(ORDER_ID, CUSTOMER_ID, amountMinor);
    }
}
