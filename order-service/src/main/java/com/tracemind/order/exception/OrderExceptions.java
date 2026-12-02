package com.tracemind.order.exception;

public final class OrderExceptions {
    private OrderExceptions() {
    }

    public static class OrderNotFound extends RuntimeException {
        public OrderNotFound() { super("Order was not found."); }
    }

    public static class ValidationFailure extends RuntimeException {
        public ValidationFailure(String message) { super(message); }
    }

    public static class CurrencyMismatch extends RuntimeException {
        public CurrencyMismatch() { super("All order items must use the same currency."); }
    }

    public static class UnsupportedPaymentMethod extends RuntimeException {
        public UnsupportedPaymentMethod() { super("Payment method is not supported."); }
    }

    public static class IdempotencyConflict extends RuntimeException {
        public IdempotencyConflict() { super("The idempotency key was reused with a different request."); }
    }

    public static class InsufficientStock extends RuntimeException {
        public InsufficientStock() { super("One or more products do not have sufficient stock."); }
    }

    public static class DependencyUnavailable extends RuntimeException {
        public DependencyUnavailable(String message, Throwable cause) { super(message, cause); }
        public DependencyUnavailable(String message) { super(message); }
    }

    public static class DependencyTimeout extends RuntimeException {
        public DependencyTimeout(String message, Throwable cause) { super(message, cause); }
        public DependencyTimeout(String message) { super(message); }
    }

    public static class DependencyError extends RuntimeException {
        public DependencyError(String message) { super(message); }
    }

    public static class DependencyBusinessFailure extends RuntimeException {
        private final int status;
        private final String code;

        public DependencyBusinessFailure(int status, String code, String message) {
            super(message);
            this.status = status;
            this.code = code;
        }

        public int status() { return status; }
        public String code() { return code; }
    }
}
