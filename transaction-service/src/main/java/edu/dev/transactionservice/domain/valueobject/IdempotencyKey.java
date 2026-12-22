package edu.dev.transactionservice.domain.valueobject;

public record IdempotencyKey(String value) {

    private static final int MAX_LENGTH = 128;

    public IdempotencyKey {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Idempotency key is required");
        }
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Idempotency key must not exceed 128 characters");
        }
    }
    public static IdempotencyKey of(String value) {
        return new IdempotencyKey(value);
    }
}
