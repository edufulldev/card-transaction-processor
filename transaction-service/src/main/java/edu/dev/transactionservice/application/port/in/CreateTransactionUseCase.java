package edu.dev.transactionservice.application.port.in;

import edu.dev.transactionservice.domain.enums.TransactionType;
import edu.dev.transactionservice.domain.model.Transaction;
import edu.dev.transactionservice.domain.valueobject.CardId;
import edu.dev.transactionservice.domain.valueobject.IdempotencyKey;
import edu.dev.transactionservice.domain.valueobject.Money;

public interface CreateTransactionUseCase {

    Transaction execute(
            CardId cardId,
            IdempotencyKey idempotencyKey,
            Money money,
            TransactionType type,
            int installments
    );
}
