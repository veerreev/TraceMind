
package com.tracemind.payment.repository;

import com.tracemind.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
            INSERT INTO payments (
                payment_id,
                order_id,
                customer_id,
                amount_minor,
                currency,
                status,
                idempotency_key,
                failure_code,
                failure_message,
                created_at,
                processed_at
            )
            VALUES (
                :paymentId,
                :orderId,
                :customerId,
                :amountMinor,
                :currency,
                :status,
                :idempotencyKey,
                :failureCode,
                :failureMessage,
                :createdAt,
                :processedAt
            )
            ON CONFLICT (idempotency_key) DO NOTHING
            """, nativeQuery = true)
    int insertIfIdempotencyKeyAbsent(
            @Param("paymentId") UUID paymentId,
            @Param("orderId") UUID orderId,
            @Param("customerId") UUID customerId,
            @Param("amountMinor") Long amountMinor,
            @Param("currency") String currency,
            @Param("status") String status,
            @Param("idempotencyKey") String idempotencyKey,
            @Param("failureCode") String failureCode,
            @Param("failureMessage") String failureMessage,
            @Param("createdAt") Instant createdAt,
            @Param("processedAt") Instant processedAt
    );
}
