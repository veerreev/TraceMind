
package com.tracemind.payment.service;

import com.tracemind.payment.dto.request.PaymentRequest;
import com.tracemind.payment.dto.response.PaymentResponse;
import com.tracemind.payment.entity.Payment;
import com.tracemind.payment.entity.PaymentStatus;
import com.tracemind.payment.exception.IdempotencyKeyConflictException;
import com.tracemind.payment.exception.PaymentNotFoundException;
import com.tracemind.payment.exception.UnsupportedPaymentMethodException;
import com.tracemind.payment.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }


    public Optional<Payment> findExistingPayment(
            String idempotencyKey,
            PaymentRequest request
    ) {
        Optional<Payment> existingPayment =
                paymentRepository.findByIdempotencyKey(idempotencyKey);

        if (existingPayment.isEmpty()) {
            return Optional.empty();
        }

        Payment payment = existingPayment.get();

        boolean sameRequest =
                Objects.equals(payment.getOrderId(), request.getOrderId())
                        && Objects.equals(payment.getCustomerId(), request.getCustomerId())
                        && Objects.equals(payment.getAmountMinor(), request.getAmountMinor())
                        && Objects.equals(payment.getCurrency(), request.getCurrency());

        if (!sameRequest) {
            throw new IdempotencyKeyConflictException(
                    "Idempotency key has already been used with a different payment request."
            );
        }

        return Optional.of(payment);
    }

    private void validatePaymentMethod(PaymentRequest request) {
        if (!"SIMULATED".equals(request.getPaymentMethod())) {
            throw new UnsupportedPaymentMethodException(
                    "The specified payment method is not supported."
            );
        }
    }

    @Value("${payment.simulation.decline-probability:0.10}")
    private double declineProbability;

    private PaymentStatus simulatePayment() {
        double randomValue = ThreadLocalRandom.current().nextDouble();

        if (randomValue < declineProbability) {
            return PaymentStatus.DECLINED;
        }

        return PaymentStatus.SUCCEEDED;
    }


    @Transactional
    public PaymentResponse processPayment(
            String idempotencyKey,
            PaymentRequest request
    ) {
        // 1. Validate the payment method
        validatePaymentMethod(request);

        // 2. Generate the payment details
        UUID paymentId = UUID.randomUUID();

        PaymentStatus status = simulatePayment();

        String failureCode = null;
        String failureMessage = null;

        if (status == PaymentStatus.DECLINED) {
            failureCode = "SIMULATED_DECLINE";
            failureMessage = "Payment was declined by the simulator.";
        }

        Instant now = Instant.now();

        // 3. Attempt an atomic insert
        int insertedRows = paymentRepository.insertIfIdempotencyKeyAbsent(
                paymentId,
                request.getOrderId(),
                request.getCustomerId(),
                request.getAmountMinor(),
                request.getCurrency(),
                status.name(),
                idempotencyKey,
                failureCode,
                failureMessage,
                now,
                now
        );

        // 4. If inserted, retrieve and return the new payment
        if (insertedRows == 1) {
            Payment savedPayment = paymentRepository.findById(paymentId)
                    .orElseThrow(() -> new IllegalStateException(
                            "Payment was inserted but could not be retrieved."
                    ));

            return toPaymentResponse(savedPayment);
        }

        // 5. If not inserted, an existing idempotency key was found.
        //    Return the existing payment if the request matches.
        Optional<Payment> existingPayment =
                findExistingPayment(idempotencyKey, request);

        if (existingPayment.isPresent()) {
            return toPaymentResponse(existingPayment.get());
        }

        // 6. This should not happen under normal database operation.
        throw new IllegalStateException(
                "Payment insertion was skipped, but no existing payment was found."
        );
    }


    private PaymentResponse toPaymentResponse(Payment payment) {
        return new PaymentResponse(
                payment.getPaymentId(),
                payment.getOrderId(),
                payment.getStatus(),
                payment.getAmountMinor(),
                payment.getCurrency(),
                payment.getFailureCode(),
                payment.getFailureMessage(),
                payment.getProcessedAt()
        );
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(UUID paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(
                        "Payment not found."
                ));

        return toPaymentResponse(payment);
    }
}
