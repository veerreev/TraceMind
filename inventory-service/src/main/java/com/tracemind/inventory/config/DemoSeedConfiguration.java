package com.tracemind.inventory.config;

import com.tracemind.inventory.entity.InventoryStock;
import com.tracemind.inventory.entity.Product;
import com.tracemind.inventory.repository.InventoryStockRepository;
import com.tracemind.inventory.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.UUID;

@Configuration
public class DemoSeedConfiguration {

    private static final List<SeedProduct> PRODUCTS = List.of(
            new SeedProduct("a6b0a15c-8c9d-4b67-9c4d-8a54e4a03c17", "Demo product", 1299, 100),
            new SeedProduct("b7c1b26d-9d0e-4c78-8d5e-9b65f5b14d28", "Demo product plus", 2599, 50),
            new SeedProduct("c8d2c37e-0e1f-4d89-9e6f-ac76a6c25e39", "Demo accessory", 499, 200)
    );

    @Bean
    CommandLineRunner seedDemoProducts(ProductRepository products, InventoryStockRepository stock) {
        return args -> PRODUCTS.forEach(seed -> {
            UUID productId = UUID.fromString(seed.id());
            if (!products.existsById(productId)) {
                products.save(new Product(productId, seed.name(), seed.priceMinor(), "INR", true));
            }
            if (!stock.existsById(productId)) {
                stock.save(new InventoryStock(productId, seed.initialStock()));
            }
        });
    }

    private record SeedProduct(String id, String name, long priceMinor, int initialStock) {
    }
}
