package edu.dev.transactionservice.domain.exception;

public class IdempotencyConflictException extends DomainException {
    public IdempotencyConflictException() {

        super("Idempotency key already used with different transaction data");
    }
}
