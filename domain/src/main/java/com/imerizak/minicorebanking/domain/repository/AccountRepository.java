package com.imerizak.minicorebanking.domain.repository;

import com.imerizak.minicorebanking.domain.model.Account;
import com.imerizak.minicorebanking.domain.model.AccountId;
import com.imerizak.minicorebanking.domain.model.Money;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AccountRepository {

    Account save(Account account);
    Optional<Account> findById(AccountId id);
    List<Account> findAll();
    Account deposit(AccountId accountId, Money amount, String idempotencyKey, Instant createdAt);
    Account withdraw(AccountId accountId, Money amount, String idempotencyKey, Instant createdAt);
}
