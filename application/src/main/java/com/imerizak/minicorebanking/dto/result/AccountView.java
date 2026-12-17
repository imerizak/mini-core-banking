package com.imerizak.minicorebanking.dto.result;

import com.imerizak.minicorebanking.domain.model.*;

import java.time.Instant;

public record AccountView(AccountId accountId,
                          Iban iban,
                          String ownerName,
                          AccountStatus status,
                          Money balance,
                          Instant createdAt) {

    public static AccountView from(Account account) {
        return new AccountView(
                account.id(),
                account.iban(),
                account.ownerName(),
                account.status(),
                account.balance(),
                account.createdAt()
        );
    }
}
