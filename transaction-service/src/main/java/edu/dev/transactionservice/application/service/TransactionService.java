package edu.dev.transactionservice.application.service;

import edu.dev.transactionservice.application.port.in.CreateTransactionUseCase;
import edu.dev.transactionservice.application.port.in.FindTransactionUseCase;
import edu.dev.transactionservice.application.port.out.TransactionRepositoryPort;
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
public class TransactionService implements CreateTransactionUseCase, FindTransactionUseCase {

    private final TransactionRepositoryPort repository;


    @Override
    @Transactional
    public Transaction execute(
            CardId cardId,
            IdempotencyKey idempotencyKey,
            Money money,
            TransactionType type,
            int installments)
    {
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

                    return repository.save(transaction);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Transaction> execute(TransactionId id) {

        return repository.findById(id);
    }
}
