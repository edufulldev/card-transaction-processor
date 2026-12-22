package edu.dev.transactionservice.infrastructure.adapter.in.web.dto.request;

import edu.dev.transactionservice.domain.enums.Currency;
import edu.dev.transactionservice.domain.enums.TransactionType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateTransactionRequest(

        @NotNull
        UUID cardId,

        @NotNull
        @DecimalMin("0.01")
        @Digits(integer = 17, fraction = 2)
        BigDecimal amount,
        @NotNull
        Currency currency,

        @NotNull
        TransactionType type,

        @NotNull
        @Min(1)
        @Max(12)
        Integer installments
) {
}
