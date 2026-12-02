package com.tracemind.inventory.exception;

public final class InventoryExceptions {
    private InventoryExceptions() {
    }

    public static class ProductNotFound extends RuntimeException {
        public ProductNotFound() { super("Product was not found."); }
    }

    public static class ProductInactive extends RuntimeException {
        public ProductInactive() { super("Product is inactive."); }
    }

    public static class InsufficientStock extends RuntimeException {
        public InsufficientStock() { super("One or more products do not have sufficient stock."); }
    }

    public static class IdempotencyConflict extends RuntimeException {
        public IdempotencyConflict() { super("The idempotency key was reused with a different request."); }
    }

    public static class ReservationNotFound extends RuntimeException {
        public ReservationNotFound() { super("Reservation was not found."); }
    }

    public static class ReservationNotCommitable extends RuntimeException {
        public ReservationNotCommitable() { super("The reservation cannot be committed in its current state."); }
    }

    public static class ReservationNotReleasable extends RuntimeException {
        public ReservationNotReleasable() { super("The reservation cannot be released in its current state."); }
    }

    public static class DuplicateProduct extends RuntimeException {
        public DuplicateProduct() { super("A product may appear only once in a reservation."); }
    }
}
