package edu.dev.transactionservice.application.port.in;

import edu.dev.transactionservice.domain.model.Transaction;
import edu.dev.transactionservice.domain.valueobject.TransactionId;

import java.util.Optional;

public interface FindTransactionUseCase {

    Optional<Transaction> execute(TransactionId id);
}
