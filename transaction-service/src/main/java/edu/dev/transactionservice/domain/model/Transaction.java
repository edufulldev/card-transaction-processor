package edu.dev.transactionservice.domain.model;

import edu.dev.transactionservice.domain.enums.TransactionStatus;
import edu.dev.transactionservice.domain.enums.TransactionType;
import edu.dev.transactionservice.domain.exception.InvalidTransactionException;
import edu.dev.transactionservice.domain.valueobject.CardId;
import edu.dev.transactionservice.domain.valueobject.IdempotencyKey;
import edu.dev.transactionservice.domain.valueobject.Money;
import edu.dev.transactionservice.domain.valueobject.TransactionId;
import edu.dev.transactionservice.domain.exception.InvalidTransactionStateException;
import java.time.Instant;
import java.util.Objects;

public class Transaction {

    private final TransactionId id;
    private final CardId cardId;
    private final IdempotencyKey idempotencyKey;
    private final Money money;
    private final TransactionType type;
    private final int installments;
    private final Instant createdAt;

    private TransactionStatus status;
    private String failureReason;
    private Instant updatedAt;

    private Transaction(
            TransactionId id,
            CardId cardId,
            IdempotencyKey idempotencyKey,
            Money money,
            TransactionType type,
            int installments,
            TransactionStatus status,
            String failureReason,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = Objects.requireNonNull(id);
        this.cardId = Objects.requireNonNull(cardId);
        this.idempotencyKey = Objects.requireNonNull(idempotencyKey);
        this.money = Objects.requireNonNull(money);
        this.type = Objects.requireNonNull(type);
        this.status = Objects.requireNonNull(status);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);

        if (installments < 1 || installments > 12) {
            throw new InvalidTransactionException(
                    "Installments must be between 1 and 12"
            );
        }

        if (type == TransactionType.DEBIT && installments != 1) {
            throw new InvalidTransactionException(
                    "Debit transactions cannot have installments"
            );
        }

        this.installments = installments;
        this.failureReason = failureReason;
    }

    public static Transaction create(
            CardId cardId,
            IdempotencyKey idempotencyKey,
            Money money,
            TransactionType type,
            int installments
    ) {
        Instant now = Instant.now();

        return new Transaction(
                TransactionId.generate(),
                cardId,
                idempotencyKey,
                money,
                type,
                installments,
                TransactionStatus.PENDING,
                null,
                now,
                now
        );
    }

    public static Transaction restore(
            TransactionId id,
            CardId cardId,
            IdempotencyKey idempotencyKey,
            Money money,
            TransactionType type,
            int installments,
            TransactionStatus status,
            String failureReason,
            Instant createdAt,
            Instant updatedAt
    ) {
        return new Transaction(
                id,
                cardId,
                idempotencyKey,
                money,
                type,
                installments,
                status,
                failureReason,
                createdAt,
                updatedAt
        );
    }

    public void startProcessing() {

        validateTransition(TransactionStatus.PENDING, TransactionStatus.PROCESSING);

        this.status = TransactionStatus.PROCESSING;
        this.updatedAt = Instant.now();
    }

    public void approve() {

        validateTransition(TransactionStatus.PROCESSING, TransactionStatus.APPROVED);

        this.status = TransactionStatus.APPROVED;
        this.failureReason = null;
        this.updatedAt = Instant.now();
    }

    public void decline(String reason) {

        validateTransition(TransactionStatus.PROCESSING, TransactionStatus.DECLINED);

        validateReason(reason);

        this.status = TransactionStatus.DECLINED;
        this.failureReason = reason;
        this.updatedAt = Instant.now();
    }

    public void fail(String reason) {

        validateTransition(TransactionStatus.PROCESSING, TransactionStatus.FAILED);

        validateReason(reason);

        this.status = TransactionStatus.FAILED;
        this.failureReason = reason;
        this.updatedAt = Instant.now();
    }

    private void validateTransition(TransactionStatus expectedStatus, TransactionStatus targetStatus) {
        if (this.status != expectedStatus) {
            throw new InvalidTransactionStateException(
                    this.status,
                    targetStatus
            );
        }
    }

    private void validateReason(String reason) {

        if (reason == null || reason.isBlank()) {
            throw new InvalidTransactionException("Transaction failure reason is required");
        }
    }

    public TransactionId getId() {
        return id;
    }

    public CardId getCardId() {
        return cardId;
    }

    public IdempotencyKey getIdempotencyKey() {
        return idempotencyKey;
    }

    public Money getMoney() {
        return money;
    }

    public TransactionType getType() {
        return type;
    }

    public int getInstallments() {
        return installments;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}