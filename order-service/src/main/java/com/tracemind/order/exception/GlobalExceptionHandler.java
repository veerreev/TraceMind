package com.tracemind.order.exception;

import com.tracemind.order.dto.response.ApiErrorResponse;
import com.tracemind.order.exception.OrderExceptions.CurrencyMismatch;
import com.tracemind.order.exception.OrderExceptions.DependencyBusinessFailure;
import com.tracemind.order.exception.OrderExceptions.DependencyError;
import com.tracemind.order.exception.OrderExceptions.DependencyTimeout;
import com.tracemind.order.exception.OrderExceptions.DependencyUnavailable;
import com.tracemind.order.exception.OrderExceptions.IdempotencyConflict;
import com.tracemind.order.exception.OrderExceptions.InsufficientStock;
import com.tracemind.order.exception.OrderExceptions.OrderNotFound;
import com.tracemind.order.exception.OrderExceptions.UnsupportedPaymentMethod;
import com.tracemind.order.exception.OrderExceptions.ValidationFailure;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(OrderNotFound.class)
    ResponseEntity<ApiErrorResponse> notFound(HttpServletRequest request) {
        return error(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "Order was not found.", request);
    }

    @ExceptionHandler(InsufficientStock.class)
    ResponseEntity<ApiErrorResponse> insufficientStock(HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, "INSUFFICIENT_STOCK", "One or more products do not have sufficient stock.", request);
    }

    @ExceptionHandler(IdempotencyConflict.class)
    ResponseEntity<ApiErrorResponse> idempotencyConflict(HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, "IDEMPOTENCY_KEY_CONFLICT", "The idempotency key was reused with a different request.", request);
    }

    @ExceptionHandler(UnsupportedPaymentMethod.class)
    ResponseEntity<ApiErrorResponse> unsupportedPayment(HttpServletRequest request) {
        return error(HttpStatus.UNPROCESSABLE_ENTITY, "UNSUPPORTED_PAYMENT_METHOD", "Payment method is not supported.", request);
    }

    @ExceptionHandler(CurrencyMismatch.class)
    ResponseEntity<ApiErrorResponse> currencyMismatch(HttpServletRequest request) {
        return error(HttpStatus.UNPROCESSABLE_ENTITY, "MIXED_CURRENCY_ORDER", "All order items must use the same currency.", request);
    }

    @ExceptionHandler(ValidationFailure.class)
    ResponseEntity<ApiErrorResponse> validationFailure(HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "The request contains invalid fields.", request);
    }

    @ExceptionHandler(DependencyBusinessFailure.class)
    ResponseEntity<ApiErrorResponse> dependencyBusiness(DependencyBusinessFailure exception, HttpServletRequest request) {
        HttpStatus status = HttpStatus.resolve(exception.status());
        return error(status == null ? HttpStatus.BAD_GATEWAY : status, exception.code(), exception.getMessage(), request);
    }

    @ExceptionHandler(DependencyTimeout.class)
    ResponseEntity<ApiErrorResponse> timeout(HttpServletRequest request) {
        return error(HttpStatus.GATEWAY_TIMEOUT, "DEPENDENCY_TIMEOUT", "A required service timed out.", request);
    }

    @ExceptionHandler(DependencyUnavailable.class)
    ResponseEntity<ApiErrorResponse> unavailable(HttpServletRequest request) {
        return error(HttpStatus.SERVICE_UNAVAILABLE, "DEPENDENCY_UNAVAILABLE", "A required service is unavailable.", request);
    }

    @ExceptionHandler(DependencyError.class)
    ResponseEntity<ApiErrorResponse> dependencyError(HttpServletRequest request) {
        return error(HttpStatus.BAD_GATEWAY, "DEPENDENCY_ERROR", "A required service returned an unusable response.", request);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class,
            MissingRequestHeaderException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class})
    ResponseEntity<ApiErrorResponse> validation(Exception exception, HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "The request contains invalid fields.", request);
    }

    @ExceptionHandler(DataAccessException.class)
    ResponseEntity<ApiErrorResponse> database(HttpServletRequest request) {
        return error(HttpStatus.SERVICE_UNAVAILABLE, "DATABASE_UNAVAILABLE", "The order database is unavailable.", request);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiErrorResponse> unexpected(HttpServletRequest request) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "An unexpected error occurred.", request);
    }

    private ResponseEntity<ApiErrorResponse> error(HttpStatus status, String code, String message,
                                                   HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ApiErrorResponse(Instant.now(), status.value(), code,
                message, List.of(), request.getHeader("X-Request-Id")));
    }
}
