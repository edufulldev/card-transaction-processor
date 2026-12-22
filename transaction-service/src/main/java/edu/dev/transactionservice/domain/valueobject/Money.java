package edu.dev.transactionservice.domain.valueobject;

import edu.dev.transactionservice.domain.enums.Currency;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Money(

        BigDecimal amount,
        Currency currency
) {

    public Money {
        Objects.requireNonNull(amount, "Amount is required");
        Objects.requireNonNull(currency, "Currency is required");

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero"
            );
        }

        amount = amount.setScale(2, RoundingMode.UNNECESSARY);
    }
}
