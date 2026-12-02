package com.tracemind.inventory.exception;

import com.tracemind.inventory.dto.response.ApiErrorResponse;
import com.tracemind.inventory.exception.InventoryExceptions.DuplicateProduct;
import com.tracemind.inventory.exception.InventoryExceptions.IdempotencyConflict;
import com.tracemind.inventory.exception.InventoryExceptions.InsufficientStock;
import com.tracemind.inventory.exception.InventoryExceptions.ProductInactive;
import com.tracemind.inventory.exception.InventoryExceptions.ProductNotFound;
import com.tracemind.inventory.exception.InventoryExceptions.ReservationNotCommitable;
import com.tracemind.inventory.exception.InventoryExceptions.ReservationNotFound;
import com.tracemind.inventory.exception.InventoryExceptions.ReservationNotReleasable;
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

    @ExceptionHandler(ProductNotFound.class)
    ResponseEntity<ApiErrorResponse> productNotFound(HttpServletRequest request) {
        return error(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND", "Product was not found.", request, List.of());
    }

    @ExceptionHandler(ProductInactive.class)
    ResponseEntity<ApiErrorResponse> productInactive(HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, "PRODUCT_INACTIVE", "Product is inactive.", request, List.of());
    }

    @ExceptionHandler(InsufficientStock.class)
    ResponseEntity<ApiErrorResponse> insufficientStock(HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, "INSUFFICIENT_STOCK", "One or more products do not have sufficient stock.", request, List.of());
    }

    @ExceptionHandler(IdempotencyConflict.class)
    ResponseEntity<ApiErrorResponse> idempotencyConflict(HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, "IDEMPOTENCY_KEY_CONFLICT", "The idempotency key was reused with a different request.", request, List.of());
    }

    @ExceptionHandler(DuplicateProduct.class)
    ResponseEntity<ApiErrorResponse> duplicateProduct(HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "A product may appear only once in a reservation.", request, List.of());
    }

    @ExceptionHandler(ReservationNotFound.class)
    ResponseEntity<ApiErrorResponse> reservationNotFound(HttpServletRequest request) {
        return error(HttpStatus.NOT_FOUND, "RESERVATION_NOT_FOUND", "Reservation was not found.", request, List.of());
    }

    @ExceptionHandler(ReservationNotCommitable.class)
    ResponseEntity<ApiErrorResponse> reservationNotCommitable(HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, "RESERVATION_NOT_COMMITTABLE", "The reservation cannot be committed in its current state.", request, List.of());
    }

    @ExceptionHandler(ReservationNotReleasable.class)
    ResponseEntity<ApiErrorResponse> reservationNotReleasable(HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, "RESERVATION_NOT_RELEASABLE", "The reservation cannot be released in its current state.", request, List.of());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class,
            MissingRequestHeaderException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class})
    ResponseEntity<ApiErrorResponse> validation(Exception exception, HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "The request contains invalid fields.", request, List.of());
    }

    @ExceptionHandler(DataAccessException.class)
    ResponseEntity<ApiErrorResponse> databaseUnavailable(HttpServletRequest request) {
        return error(HttpStatus.SERVICE_UNAVAILABLE, "DATABASE_UNAVAILABLE", "The inventory database is unavailable.", request, List.of());
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiErrorResponse> unexpected(HttpServletRequest request) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "An unexpected error occurred.", request, List.of());
    }

    private ResponseEntity<ApiErrorResponse> error(HttpStatus status, String code, String message,
                                                   HttpServletRequest request,
                                                   List<ApiErrorResponse.ErrorDetail> details) {
        String requestId = request.getHeader("X-Request-Id");
        return ResponseEntity.status(status).body(new ApiErrorResponse(
                Instant.now(), status.value(), code, message, details, requestId));
    }
}
