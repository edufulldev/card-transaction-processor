package edu.dev.transactionservice.application.service;

import edu.dev.transactionservice.application.port.in.CreateTransactionUseCase;
import edu.dev.transactionservice.application.port.in.FindTransactionUseCase;
import edu.dev.transactionservice.application.port.in.ProcessTransactionResultUseCase;
import edu.dev.transactionservice.application.port.out.TransactionEventPublisherPort;
import edu.dev.transactionservice.application.port.out.TransactionRepositoryPort;
import edu.dev.transactionservice.domain.enums.TransactionStatus;
import edu.dev.transactionservice.domain.enums.TransactionType;
import edu.dev.transactionservice.domain.exception.IdempotencyConflictException;
import edu.dev.transactionservice.domain.model.Transaction;
import edu.dev.transactionservice.domain.valueobject.CardId;
import edu.dev.transactionservice.domain.valueobject.IdempotencyKey;
import edu.dev.transactionservice.domain.valueobject.Money;
import edu.dev.transactionservice.domain.valueobject.TransactionId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TransactionService implements
        CreateTransactionUseCase,
        FindTransactionUseCase,
        ProcessTransactionResultUseCase {

    private final TransactionRepositoryPort repository;
    private final TransactionEventPublisherPort eventPublisher;

    @Override
    @Transactional
    public Transaction execute(
            CardId cardId,
            IdempotencyKey idempotencyKey,
            Money money,
            TransactionType type,
            int installments
    ) {

        return repository.findByIdempotencyKey(idempotencyKey)
                .map(existing -> {

                    boolean sameRequest =
                            existing.getCardId().equals(cardId)
                                    && existing.getMoney().equals(money)
                                    && existing.getType() == type
                                    && existing.getInstallments() == installments;

                    if (!sameRequest) {
                        throw new IdempotencyConflictException();
                    }

                    return existing;
                })
                .orElseGet(() -> {

                    Transaction transaction = Transaction.create(
                            cardId,
                            idempotencyKey,
                            money,
                            type,
                            installments
                    );

                    transaction.startProcessing();

                    Transaction savedTransaction =
                            repository.save(transaction);

                    eventPublisher.publishTransactionRequested(
                            savedTransaction
                    );

                    return savedTransaction;
                });
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Transaction> execute(TransactionId id) {

        return repository.findById(id);
    }

    @Override
    @Transactional
    public void execute(
            TransactionId transactionId,
            TransactionStatus status,
            String reason
    ) {

        Transaction transaction = repository.findById(transactionId)
                .orElseThrow(() ->
                        new IllegalStateException("Transaction not found"));

        if (status != TransactionStatus.APPROVED
                && status != TransactionStatus.DECLINED
                && status != TransactionStatus.FAILED) {

            throw new IllegalArgumentException(
                    "Invalid authorization result"
            );
        }

        if (transaction.getStatus() == status) {
            return;
        }

        switch (status) {
            case APPROVED -> transaction.approve();
            case DECLINED -> transaction.decline(reason);
            case FAILED -> transaction.fail(reason);
            default -> throw new IllegalArgumentException(
                    "Invalid authorization result"
            );
        }

        repository.save(transaction);
    }
}