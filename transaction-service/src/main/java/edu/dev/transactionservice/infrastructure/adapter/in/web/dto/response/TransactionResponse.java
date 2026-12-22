package edu.dev.transactionservice.infrastructure.adapter.in.web.dto.response;

import edu.dev.transactionservice.domain.enums.Currency;
import edu.dev.transactionservice.domain.enums.TransactionStatus;
import edu.dev.transactionservice.domain.enums.TransactionType;
import edu.dev.transactionservice.domain.model.Transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(

        UUID id,
        UUID cardId,
        BigDecimal amount,
        Currency currency,
        TransactionType type,
        int installments,
        TransactionStatus status,
        String failureReason,
        Instant createdAt,
        Instant updatedAt
) {

    public static TransactionResponse from(Transaction transaction) {

        return new TransactionResponse(
                transaction.getId().value(),
                transaction.getCardId().value(),
                transaction.getMoney().amount(),
                transaction.getMoney().currency(),
                transaction.getType(),
                transaction.getInstallments(),
                transaction.getStatus(),
                transaction.getFailureReason(),
                transaction.getCreatedAt(),
                transaction.getUpdatedAt()
        );
    }
}
