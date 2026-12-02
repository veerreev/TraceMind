package com.tracemind.order.config;

import com.tracemind.order.client.InventoryClient;
import com.tracemind.order.client.PaymentClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class ClientConfiguration {

    @Bean
    InventoryClient inventoryClient(
            @Value("${inventory.service.base-url}") String baseUrl,
            @Value("${order.client.inventory-connect-timeout}") Duration connectTimeout,
            @Value("${order.client.inventory-response-timeout}") Duration responseTimeout) {
        return new InventoryClient(restClient(baseUrl, connectTimeout, responseTimeout));
    }

    @Bean
    PaymentClient paymentClient(
            @Value("${payment.service.base-url}") String baseUrl,
            @Value("${order.client.payment-connect-timeout}") Duration connectTimeout,
            @Value("${order.client.payment-response-timeout}") Duration responseTimeout) {
        return new PaymentClient(restClient(baseUrl, connectTimeout, responseTimeout));
    }

    private RestClient restClient(String baseUrl, Duration connectTimeout, Duration responseTimeout) {
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(connectTimeout).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(responseTimeout);
        return RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }
}
