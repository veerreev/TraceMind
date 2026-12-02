package com.tracemind.gateway.service;

import com.tracemind.gateway.dto.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpHeaders.ACCEPT;
import static org.springframework.http.HttpHeaders.CONTENT_TYPE;

@Service
public class GatewayForwardingService {

    private final RestClient orderClient;
    public GatewayForwardingService(RestClient orderClient) {
        this.orderClient = orderClient;
    }

    public ResponseEntity<String> create(String body, HttpServletRequest request) {
        return forward(true, body, null, request);
    }

    public ResponseEntity<String> retrieve(UUID orderId, HttpServletRequest request) {
        return forward(false, null, orderId, request);
    }

    private ResponseEntity<String> forward(boolean create, String body, UUID orderId,
                                           HttpServletRequest request) {
        String requestId = requestId(request);
        try {
            return orderClient.method(create ? org.springframework.http.HttpMethod.POST : org.springframework.http.HttpMethod.GET)
                    .uri(create ? "/internal/v1/orders" : "/internal/v1/orders/{orderId}", orderId)
                    .headers(headers -> copyHeaders(headers, request, requestId))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body == null ? "" : body)
                    .exchange((clientRequest, clientResponse) -> {
                        String responseBody = readBody(clientResponse);
                        HttpHeaders responseHeaders = new HttpHeaders();
                        MediaType contentType = clientResponse.getHeaders().getContentType();
                        if (contentType != null) {
                            responseHeaders.setContentType(contentType);
                        }
                        return ResponseEntity.status(clientResponse.getStatusCode())
                                .headers(responseHeaders).body(responseBody);
                    });
        } catch (ResourceAccessException exception) {
            return error(HttpStatus.GATEWAY_TIMEOUT, "DEPENDENCY_TIMEOUT",
                    "The Order Service timed out.", requestId);
        } catch (RestClientException exception) {
            return error(HttpStatus.SERVICE_UNAVAILABLE, "DEPENDENCY_UNAVAILABLE",
                    "The Order Service is unavailable.", requestId);
        }
    }

    private void copyHeaders(HttpHeaders headers, HttpServletRequest request, String requestId) {
        headers.set(ACCEPT, MediaType.APPLICATION_JSON_VALUE);
        headers.set(CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        headers.set("X-Request-Id", requestId);
        copyIfPresent(headers, request, "X-Correlation-Id");
        copyIfPresent(headers, request, "traceparent");
        if (request.getHeader("Idempotency-Key") != null) {
            headers.set("Idempotency-Key", request.getHeader("Idempotency-Key"));
        }
    }

    private void copyIfPresent(HttpHeaders headers, HttpServletRequest request, String name) {
        String value = request.getHeader(name);
        if (value != null && !value.isBlank()) {
            headers.set(name, value);
        }
    }

    private String requestId(HttpServletRequest request) {
        String value = request.getHeader("X-Request-Id");
        return value == null || value.isBlank() ? UUID.randomUUID().toString() : value;
    }

    private String readBody(org.springframework.http.client.ClientHttpResponse response) throws IOException {
        return StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);
    }

    private ResponseEntity<String> error(HttpStatus status, String code, String message, String requestId) {
        String json = "{\"timestamp\":\"" + Instant.now() + "\",\"status\":" + status.value()
                + ",\"code\":\"" + code + "\",\"message\":\"" + message.replace("\"", "'")
                + "\",\"details\":[],\"requestId\":\"" + requestId + "\"}";
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(json);
    }
}
