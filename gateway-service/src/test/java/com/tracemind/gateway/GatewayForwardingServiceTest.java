package com.tracemind.gateway;

import com.tracemind.gateway.service.GatewayForwardingService;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GatewayForwardingServiceTest {

    private HttpServer server;
    private String baseUrl;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/internal/v1/orders", exchange -> {
            assertEquals("POST", exchange.getRequestMethod());
            assertEquals("client-key", exchange.getRequestHeaders().getFirst("Idempotency-Key"));
            assertEquals("request-1", exchange.getRequestHeaders().getFirst("X-Request-Id"));
            byte[] response = "{\"orderId\":\"demo\"}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(201, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();
        baseUrl = "http://localhost:" + server.getAddress().getPort();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void preservesDownstreamStatusBodyAndHeaders() {
        GatewayForwardingService service = new GatewayForwardingService(
                RestClient.builder().baseUrl(baseUrl).build());
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Idempotency-Key", "client-key");
        request.addHeader("X-Request-Id", "request-1");
        request.addHeader("X-Correlation-Id", UUID.randomUUID().toString());

        ResponseEntity<String> response = service.create("{\"customerId\":\"demo\"}", request);

        assertEquals(201, response.getStatusCode().value());
        assertEquals("{\"orderId\":\"demo\"}", response.getBody());
    }
}
