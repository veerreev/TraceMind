
package com.tracemind.payment;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PaymentControllerIntegrationTests {

    private static final String PAYMENT_ENDPOINT =
            "/internal/v1/payments";

    private static final String ORDER_ID =
            "1b72cb34-ff0c-48f4-bd57-b45d0c9a4a21";

    private static final String CUSTOMER_ID =
            "f43c2d4e-8f4e-4c1a-9d6d-42e1fcbf52d2";

    @Autowired
    private MockMvc mockMvc;


    // --------------------------------------------------
    // 1. CREATE PAYMENT
    // --------------------------------------------------

    @Test
    void createPayment_returns201AndPaymentDetails() throws Exception {

        String idempotencyKey = UUID.randomUUID().toString();

        mockMvc.perform(
                        post(PAYMENT_ENDPOINT)
                                .header("Idempotency-Key", idempotencyKey)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createRequestBody(2598, "SIMULATED"))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentId").isNotEmpty())
                .andExpect(jsonPath("$.orderId").value(ORDER_ID))
                .andExpect(jsonPath("$.status").value(
                        anyOf(is("SUCCEEDED"), is("DECLINED"))
                ))
                .andExpect(jsonPath("$.amountMinor").value(2598))
                .andExpect(jsonPath("$.currency").value("INR"))
                .andExpect(jsonPath("$.processedAt").isNotEmpty());
    }


    // --------------------------------------------------
    // 2. RETRIEVE PAYMENT
    // --------------------------------------------------

    @Test
    void getPayment_returnsExistingPayment() throws Exception {

        String idempotencyKey = UUID.randomUUID().toString();

        MvcResult creationResult = submitPayment(
                idempotencyKey,
                2598,
                "SIMULATED"
        );

        String responseBody =
                creationResult.getResponse().getContentAsString();

        String paymentId =
                JsonPath.read(responseBody, "$.paymentId");

        mockMvc.perform(
                        get(PAYMENT_ENDPOINT + "/" + paymentId)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentId").value(paymentId))
                .andExpect(jsonPath("$.orderId").value(ORDER_ID))
                .andExpect(jsonPath("$.amountMinor").value(2598))
                .andExpect(jsonPath("$.currency").value("INR"))
                .andExpect(jsonPath("$.status").value(
                        anyOf(is("SUCCEEDED"), is("DECLINED"))
                ));
    }


    // --------------------------------------------------
    // 3. IDEMPOTENCY: SAME KEY + SAME REQUEST
    // --------------------------------------------------

    @Test
    void createPayment_withSameIdempotencyKeyAndRequest_returnsOriginalPayment()
            throws Exception {

        String idempotencyKey = UUID.randomUUID().toString();

        MvcResult firstResult = submitPayment(
                idempotencyKey,
                2598,
                "SIMULATED"
        );

        MvcResult secondResult = submitPayment(
                idempotencyKey,
                2598,
                "SIMULATED"
        );

        String firstPaymentId = JsonPath.read(
                firstResult.getResponse().getContentAsString(),
                "$.paymentId"
        );

        String secondPaymentId = JsonPath.read(
                secondResult.getResponse().getContentAsString(),
                "$.paymentId"
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                201,
                firstResult.getResponse().getStatus()
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                201,
                secondResult.getResponse().getStatus()
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                firstPaymentId,
                secondPaymentId,
                "A retry must return the original payment."
        );
    }


    // --------------------------------------------------
    // 4. IDEMPOTENCY: SAME KEY + DIFFERENT REQUEST
    // --------------------------------------------------

    @Test
    void createPayment_withSameIdempotencyKeyAndDifferentRequest_returns409()
            throws Exception {

        String idempotencyKey = UUID.randomUUID().toString();

        submitPayment(
                idempotencyKey,
                2598,
                "SIMULATED"
        );

        mockMvc.perform(
                        post(PAYMENT_ENDPOINT)
                                .header("Idempotency-Key", idempotencyKey)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createRequestBody(3000, "SIMULATED"))
                )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code")
                        .value("IDEMPOTENCY_KEY_CONFLICT"));
    }


    // --------------------------------------------------
    // 5. UNSUPPORTED PAYMENT METHOD
    // --------------------------------------------------

    @Test
    void createPayment_withUnsupportedPaymentMethod_returns422()
            throws Exception {

        String idempotencyKey = UUID.randomUUID().toString();

        mockMvc.perform(
                        post(PAYMENT_ENDPOINT)
                                .header("Idempotency-Key", idempotencyKey)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createRequestBody(2598, "CREDIT_CARD"))
                )
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.code")
                        .value("UNSUPPORTED_PAYMENT_METHOD"));
    }


    // --------------------------------------------------
    // 6. INVALID PAYMENT REQUEST
    // --------------------------------------------------

    @Test
    void createPayment_withInvalidAmount_returns400()
            throws Exception {

        String idempotencyKey = UUID.randomUUID().toString();

        mockMvc.perform(
                        post(PAYMENT_ENDPOINT)
                                .header("Idempotency-Key", idempotencyKey)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createRequestBody(0, "SIMULATED"))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("VALIDATION_ERROR"));
    }


    // --------------------------------------------------
    // 7. PAYMENT NOT FOUND
    // --------------------------------------------------

    @Test
    void getPayment_withUnknownPaymentId_returns404()
            throws Exception {

        UUID unknownPaymentId = UUID.randomUUID();

        mockMvc.perform(
                        get(PAYMENT_ENDPOINT + "/" + unknownPaymentId)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code")
                        .value("PAYMENT_NOT_FOUND"));
    }


    // --------------------------------------------------
    // 8. INVALID PAYMENT ID
    // --------------------------------------------------

    @Test
    void getPayment_withInvalidPaymentId_returns400()
            throws Exception {

        mockMvc.perform(
                        get(PAYMENT_ENDPOINT + "/not-a-valid-uuid")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("INVALID_PAYMENT_ID"));
    }


    // --------------------------------------------------
    // HELPER METHODS
    // --------------------------------------------------

    private MvcResult submitPayment(
            String idempotencyKey,
            long amountMinor,
            String paymentMethod
    ) throws Exception {

        return mockMvc.perform(
                post(PAYMENT_ENDPOINT)
                        .header("Idempotency-Key", idempotencyKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequestBody(
                                amountMinor,
                                paymentMethod
                        ))
        ).andReturn();
    }


    private String createRequestBody(
            long amountMinor,
            String paymentMethod
    ) {

        return """
                {
                    "orderId": "%s",
                    "customerId": "%s",
                    "amountMinor": %d,
                    "currency": "INR",
                    "paymentMethod": "%s"
                }
                """.formatted(
                ORDER_ID,
                CUSTOMER_ID,
                amountMinor,
                paymentMethod
        );
    }

    @Test
    void createPayment_withoutIdempotencyKey_returns400() throws Exception {
        mockMvc.perform(post(PAYMENT_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequestBody(2598, "SIMULATED")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void createPayment_withMalformedJson_returns400() throws Exception {
        mockMvc.perform(post(PAYMENT_ENDPOINT)
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ invalid json }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void createPayment_withMissingOrderId_returns400() throws Exception {
        String requestBody = """
            {
                "customerId": "%s",
                "amountMinor": 2598,
                "currency": "INR",
                "paymentMethod": "SIMULATED"
            }
            """.formatted(CUSTOMER_ID);

        mockMvc.perform(post(PAYMENT_ENDPOINT)
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void createPayment_withMissingCustomerId_returns400() throws Exception {
        String requestBody = """
            {
                "orderId": "%s",
                "amountMinor": 2598,
                "currency": "INR",
                "paymentMethod": "SIMULATED"
            }
            """.formatted(ORDER_ID);

        mockMvc.perform(post(PAYMENT_ENDPOINT)
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void createPayment_withNegativeAmount_returns400() throws Exception {
        mockMvc.perform(post(PAYMENT_ENDPOINT)
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequestBody(-100, "SIMULATED")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void createPayment_withLowercaseCurrency_returns400() throws Exception {
        String requestBody = """
            {
                "orderId": "%s",
                "customerId": "%s",
                "amountMinor": 2598,
                "currency": "inr",
                "paymentMethod": "SIMULATED"
            }
            """.formatted(ORDER_ID, CUSTOMER_ID);

        mockMvc.perform(post(PAYMENT_ENDPOINT)
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void createPayment_withBlankPaymentMethod_returns400() throws Exception {
        mockMvc.perform(post(PAYMENT_ENDPOINT)
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequestBody(2598, "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void createPayment_withSameOrderIdAndDifferentIdempotencyKeys_createsSeparatePayments()
            throws Exception {
        String firstKey = UUID.randomUUID().toString();
        String secondKey = UUID.randomUUID().toString();

        MvcResult firstResult = submitPayment(firstKey, 2598, "SIMULATED");
        MvcResult secondResult = submitPayment(secondKey, 2598, "SIMULATED");

        String firstPaymentId = JsonPath.read(
                firstResult.getResponse().getContentAsString(), "$.paymentId");

        String secondPaymentId = JsonPath.read(
                secondResult.getResponse().getContentAsString(), "$.paymentId");

        org.junit.jupiter.api.Assertions.assertEquals(
                201, firstResult.getResponse().getStatus());

        org.junit.jupiter.api.Assertions.assertEquals(
                201, secondResult.getResponse().getStatus());

        org.junit.jupiter.api.Assertions.assertNotEquals(
                firstPaymentId,
                secondPaymentId,
                "Different idempotency keys should create separate payment attempts.");
    }

    @Test
    void healthEndpoint_returnsUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void readinessEndpoint_returnsUp() throws Exception {
        mockMvc.perform(get("/actuator/health/readiness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
