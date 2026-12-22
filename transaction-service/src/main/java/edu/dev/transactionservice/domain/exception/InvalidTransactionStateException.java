package edu.dev.transactionservice.domain.exception;

import edu.dev.transactionservice.domain.enums.TransactionStatus;

public class InvalidTransactionStateException extends DomainException {

    public InvalidTransactionStateException(
            TransactionStatus currentStatus,
            TransactionStatus targetStatus
    ) {
        super(
                "Invalid transaction state transition from "
                        + currentStatus + " to " + targetStatus
        );
    }
}