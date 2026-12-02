package com.tracemind.order.client;

import com.tracemind.order.exception.OrderExceptions.DependencyError;
import com.tracemind.order.exception.OrderExceptions.DependencyTimeout;
import com.tracemind.order.exception.OrderExceptions.DependencyUnavailable;
import com.tracemind.order.exception.OrderExceptions.UnsupportedPaymentMethod;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.UUID;

public class PaymentClient {

    private final RestClient client;

    public PaymentClient(RestClient client) {
        this.client = client;
    }

    public PaymentResponse process(PaymentRequest request, String idempotencyKey) {
        ResourceAccessException firstTimeout = null;
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                return client.post().uri("/internal/v1/payments")
                        .header("Idempotency-Key", idempotencyKey)
                        .body(request).retrieve().body(PaymentResponse.class);
            } catch (RestClientResponseException exception) {
                int status = exception.getStatusCode().value();
                if (status == 422) {
                    throw new UnsupportedPaymentMethod();
                }
                if (status >= 500) {
                    throw new DependencyError("Payment Service returned an unusable response.");
                }
                throw new DependencyError("Payment Service rejected the operation.");
            } catch (ResourceAccessException exception) {
                firstTimeout = exception;
            } catch (RestClientException exception) {
                throw new DependencyUnavailable("Payment Service is unavailable.", exception);
            }
        }
        throw new DependencyTimeout("Payment outcome could not be established after a same-key retry.", firstTimeout);
    }

    public record PaymentRequest(UUID orderId, UUID customerId, long amountMinor,
                                 String currency, String paymentMethod) {
    }

    public record PaymentResponse(UUID paymentId, UUID orderId, String status,
                                  long amountMinor, String currency, String failureCode,
                                  String failureMessage, String processedAt) {
    }
}
