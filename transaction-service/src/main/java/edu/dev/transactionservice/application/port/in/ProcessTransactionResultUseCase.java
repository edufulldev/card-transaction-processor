package edu.dev.transactionservice.application.port.in;

import edu.dev.transactionservice.domain.enums.TransactionStatus;
import edu.dev.transactionservice.domain.valueobject.TransactionId;

public interface ProcessTransactionResultUseCase {

    void execute(
            TransactionId transactionId,
            TransactionStatus status,
            String reason
    );
}
