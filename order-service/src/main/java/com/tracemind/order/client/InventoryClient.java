package com.tracemind.order.client;

import com.tracemind.order.dto.request.OrderItemRequest;
import com.tracemind.order.exception.OrderExceptions.DependencyBusinessFailure;
import com.tracemind.order.exception.OrderExceptions.DependencyError;
import com.tracemind.order.exception.OrderExceptions.DependencyTimeout;
import com.tracemind.order.exception.OrderExceptions.DependencyUnavailable;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.UUID;

public class InventoryClient {

    private final RestClient client;

    public InventoryClient(RestClient client) {
        this.client = client;
    }

    public Product getProduct(UUID productId) {
        try {
            return client.get().uri("/internal/v1/products/{id}", productId)
                    .retrieve().body(Product.class);
        } catch (RestClientResponseException exception) {
            throw business(exception);
        } catch (ResourceAccessException exception) {
            throw new DependencyTimeout("Inventory product lookup timed out.", exception);
        } catch (RestClientException exception) {
            throw new DependencyUnavailable("Inventory Service is unavailable.", exception);
        }
    }

    public Reservation reserve(UUID orderId, List<OrderItemRequest> items, String idempotencyKey) {
        try {
            return client.post().uri("/internal/v1/inventory/reservations")
                    .header("Idempotency-Key", idempotencyKey)
                    .body(new ReservationRequest(orderId, items))
                    .retrieve().body(Reservation.class);
        } catch (RestClientResponseException exception) {
            throw business(exception);
        } catch (ResourceAccessException exception) {
            throw new DependencyTimeout("Inventory reservation timed out.", exception);
        } catch (RestClientException exception) {
            throw new DependencyUnavailable("Inventory Service is unavailable.", exception);
        }
    }

    public Reservation commit(UUID reservationId) {
        return changeReservation("/internal/v1/inventory/reservations/{id}/commit", reservationId,
                "Inventory reservation commit timed out.");
    }

    public Reservation release(UUID reservationId) {
        try {
            return client.delete().uri("/internal/v1/inventory/reservations/{id}", reservationId)
                    .retrieve().body(Reservation.class);
        } catch (RestClientResponseException exception) {
            throw business(exception);
        } catch (ResourceAccessException exception) {
            throw new DependencyTimeout("Inventory reservation release timed out.", exception);
        } catch (RestClientException exception) {
            throw new DependencyUnavailable("Inventory Service is unavailable.", exception);
        }
    }

    private Reservation changeReservation(String path, UUID reservationId, String timeoutMessage) {
        try {
            return client.post().uri(path, reservationId).retrieve().body(Reservation.class);
        } catch (RestClientResponseException exception) {
            throw business(exception);
        } catch (ResourceAccessException exception) {
            throw new DependencyTimeout(timeoutMessage, exception);
        } catch (RestClientException exception) {
            throw new DependencyUnavailable("Inventory Service is unavailable.", exception);
        }
    }

    private RuntimeException business(RestClientResponseException exception) {
        int status = exception.getStatusCode().value();
        String body = exception.getResponseBodyAsString();
        String code = body.contains("INSUFFICIENT_STOCK") ? "INSUFFICIENT_STOCK"
                : body.contains("PRODUCT_INACTIVE") ? "PRODUCT_INACTIVE"
                : body.contains("PRODUCT_NOT_FOUND") ? "PRODUCT_NOT_FOUND"
                : body.contains("RESERVATION_NOT_RELEASABLE") ? "RESERVATION_NOT_RELEASABLE"
                : body.contains("RESERVATION_NOT_COMMITTABLE") ? "RESERVATION_NOT_COMMITTABLE"
                : "DEPENDENCY_ERROR";
        if (status >= 500) {
            return new DependencyError("Inventory Service returned an unusable response.");
        }
        return new DependencyBusinessFailure(status, code, "Inventory Service rejected the operation.");
    }

    public record Product(UUID productId, String name, long unitPriceMinor, String currency, boolean active) {
    }

    public record ReservationRequest(UUID orderId, List<OrderItemRequest> items) {
    }

    public record Reservation(UUID reservationId, UUID orderId, String status) {
    }
}
