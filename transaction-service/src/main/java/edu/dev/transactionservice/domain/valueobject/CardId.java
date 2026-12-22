package edu.dev.transactionservice.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

public record CardId(UUID value) {

    public CardId {
        Objects.requireNonNull(value, "Card ID is required");
    }

    public static CardId of(UUID value) {
        return new CardId(value);
    }
}
