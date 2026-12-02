
package com.tracemind.payment.exception;

import com.tracemind.payment.dto.response.ApiErrorResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
        request = new MockHttpServletRequest();
    }

    @Test
    void handleDatabaseError_returns503() {

        DataAccessResourceFailureException exception =
                new DataAccessResourceFailureException(
                        "Database connection failed."
                );

        ResponseEntity<ApiErrorResponse> response =
                exceptionHandler.handleDatabaseError(exception, request);

        assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE,
                response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertEquals(
                503,
                response.getBody().getStatus()
        );

        assertEquals(
                "DATABASE_UNAVAILABLE",
                response.getBody().getCode()
        );

        assertEquals(
                "The payment service database is currently unavailable.",
                response.getBody().getMessage()
        );

        assertTrue(response.getBody().getDetails().isEmpty());
    }

    @Test
    void handleDatabaseError_doesNotExposeInternalExceptionDetails() {

        DataAccessResourceFailureException exception =
                new DataAccessResourceFailureException(
                        "Sensitive database connection information."
                );

        ResponseEntity<ApiErrorResponse> response =
                exceptionHandler.handleDatabaseError(exception, request);

        assertNotNull(response.getBody());

        assertFalse(
                response.getBody().getMessage().contains(
                        "Sensitive database connection information."
                )
        );
    }

    @Test
    void handleUnexpectedError_returns500() {

        Exception exception =
                new IllegalStateException("Unexpected internal failure.");

        ResponseEntity<ApiErrorResponse> response =
                exceptionHandler.handleUnexpectedError(exception, request);

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertEquals(
                500,
                response.getBody().getStatus()
        );

        assertEquals(
                "PAYMENT_PROCESSING_ERROR",
                response.getBody().getCode()
        );

        assertEquals(
                "An unexpected error occurred while processing the payment.",
                response.getBody().getMessage()
        );

        assertTrue(response.getBody().getDetails().isEmpty());
    }

    @Test
    void handleUnexpectedError_doesNotExposeInternalExceptionDetails() {

        Exception exception =
                new RuntimeException("Sensitive internal information.");

        ResponseEntity<ApiErrorResponse> response =
                exceptionHandler.handleUnexpectedError(exception, request);

        assertNotNull(response.getBody());

        assertFalse(
                response.getBody().getMessage().contains(
                        "Sensitive internal information."
                )
        );
    }

    @Test
    void errorResponse_containsTimestamp() {

        DataAccessResourceFailureException exception =
                new DataAccessResourceFailureException("Database failure.");

        ResponseEntity<ApiErrorResponse> response =
                exceptionHandler.handleDatabaseError(exception, request);

        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getTimestamp());
    }

    @Test
    void errorResponse_propagatesRequestId() {

        String requestId = "test-request-123";

        request.addHeader("X-Request-Id", requestId);

        Exception exception =
                new IllegalStateException("Unexpected failure.");

        ResponseEntity<ApiErrorResponse> response =
                exceptionHandler.handleUnexpectedError(exception, request);

        assertNotNull(response.getBody());

        assertEquals(
                requestId,
                response.getBody().getRequestId()
        );
    }

    @Test
    void errorResponse_hasNullRequestIdWhenHeaderIsAbsent() {

        Exception exception =
                new IllegalStateException("Unexpected failure.");

        ResponseEntity<ApiErrorResponse> response =
                exceptionHandler.handleUnexpectedError(exception, request);

        assertNotNull(response.getBody());

        assertNull(response.getBody().getRequestId());
    }
}
