package com.imerizak.minicorebanking.domain.model;

import java.util.Objects;
import java.util.UUID;

public record LedgerEntryId(UUID value) {

    public LedgerEntryId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public static LedgerEntryId generate() {
        return new LedgerEntryId(UUID.randomUUID());
    }
}
