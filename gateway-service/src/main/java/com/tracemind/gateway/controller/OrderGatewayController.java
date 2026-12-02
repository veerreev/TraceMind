package com.tracemind.gateway.controller;

import com.tracemind.gateway.service.GatewayForwardingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderGatewayController {

    private final GatewayForwardingService forwardingService;

    public OrderGatewayController(GatewayForwardingService forwardingService) {
        this.forwardingService = forwardingService;
    }

    @PostMapping
    public ResponseEntity<String> create(@RequestBody String body, HttpServletRequest request) {
        return forwardingService.create(body, request);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<String> retrieve(@PathVariable UUID orderId, HttpServletRequest request) {
        return forwardingService.retrieve(orderId, request);
    }
}
