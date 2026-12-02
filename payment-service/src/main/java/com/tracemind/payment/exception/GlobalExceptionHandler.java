
package com.tracemind.payment.exception;

import com.tracemind.payment.dto.response.ApiErrorResponse;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Helper method to construct a consistent error response
    private ResponseEntity<ApiErrorResponse> buildErrorResponse(
            HttpStatus status,
            String code,
            String message,
            List<ApiErrorResponse.ErrorDetail> details,
            HttpServletRequest request
    ) {

        ApiErrorResponse response = new ApiErrorResponse(
                Instant.now(),
                status.value(),
                code,
                message,
                details,
                request.getHeader("X-Request-Id")
        );

        return ResponseEntity.status(status).body(response);
    }

    // 404 - Payment not found
    @ExceptionHandler(PaymentNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handlePaymentNotFound(
            PaymentNotFoundException exception,
            HttpServletRequest request
    ) {

        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                "PAYMENT_NOT_FOUND",
                exception.getMessage(),
                List.of(),
                request
        );
    }

    // 409 - Idempotency key reused with different request
    @ExceptionHandler(IdempotencyKeyConflictException.class)
    public ResponseEntity<ApiErrorResponse> handleIdempotencyConflict(
            IdempotencyKeyConflictException exception,
            HttpServletRequest request
    ) {

        return buildErrorResponse(
                HttpStatus.CONFLICT,
                "IDEMPOTENCY_KEY_CONFLICT",
                exception.getMessage(),
                List.of(),
                request
        );
    }

    // 422 - Unsupported payment method
    @ExceptionHandler(UnsupportedPaymentMethodException.class)
    public ResponseEntity<ApiErrorResponse> handleUnsupportedPaymentMethod(
            UnsupportedPaymentMethodException exception,
            HttpServletRequest request
    ) {

        return buildErrorResponse(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "UNSUPPORTED_PAYMENT_METHOD",
                exception.getMessage(),
                List.of(),
                request
        );
    }

    // 400 - Bean validation failures
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {

        List<ApiErrorResponse.ErrorDetail> details =
                exception.getBindingResult()
                        .getFieldErrors()
                        .stream()
                        .map(error -> new ApiErrorResponse.ErrorDetail(
                                error.getField(),
                                error.getDefaultMessage()
                        ))
                        .toList();

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                "The request contains invalid fields.",
                details,
                request
        );
    }

    // 400 - Malformed JSON request body
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleMalformedJson(
            HttpMessageNotReadableException exception,
            HttpServletRequest request
    ) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                "The request body is malformed or contains invalid values.",
                List.of(),
                request
        );
    }

    // 400 - Missing required request header
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingHeader(
            MissingRequestHeaderException exception,
            HttpServletRequest request
    ) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                "Required request header is missing: "
                        + exception.getHeaderName(),
                List.of(),
                request
        );
    }

    // 400 - Invalid payment UUID in the URL
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidPaymentId(
            MethodArgumentTypeMismatchException exception,
            HttpServletRequest request
    ) {

        if ("paymentId".equals(exception.getName())) {
            return buildErrorResponse(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_PAYMENT_ID",
                    "The supplied payment ID is not a valid UUID.",
                    List.of(),
                    request
            );
        }

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                "A request parameter contains an invalid value.",
                List.of(),
                request
        );
    }

    // 503 - Database unavailable
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiErrorResponse> handleDatabaseError(
            DataAccessException exception,
            HttpServletRequest request
    ) {

        log.error("Database operation failed", exception);

        return buildErrorResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                "DATABASE_UNAVAILABLE",
                "The payment service database is currently unavailable.",
                List.of(),
                request
        );
    }

    // 500 - Unexpected application error
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpectedError(
            Exception exception,
            HttpServletRequest request
    ) {

        log.error("Unexpected error while processing payment request",
                exception);

        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "PAYMENT_PROCESSING_ERROR",
                "An unexpected error occurred while processing the payment.",
                List.of(),
                request
        );
    }
}
