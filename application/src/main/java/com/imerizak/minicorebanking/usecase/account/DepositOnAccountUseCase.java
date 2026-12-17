package com.imerizak.minicorebanking.usecase.account;

import com.imerizak.minicorebanking.domain.exception.AccountNotFoundException;
import com.imerizak.minicorebanking.domain.model.Account;
import com.imerizak.minicorebanking.domain.model.AccountId;
import com.imerizak.minicorebanking.domain.model.Money;
import com.imerizak.minicorebanking.domain.repository.AccountRepository;
import com.imerizak.minicorebanking.dto.result.AccountView;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;

@Service
public class DepositOnAccountUseCase {

    private final AccountRepository accountRepository;
    private final Clock clock;

    public DepositOnAccountUseCase(AccountRepository accountRepository, Clock clock) {
        this.accountRepository = accountRepository;
        this.clock = clock;
    }

    public AccountView execute(AccountId accountId, BigDecimal amount, String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency-Key must not be blank");
        }
        if (idempotencyKey.length() > 128) {
            throw new IllegalArgumentException("Idempotency-Key must not exceed 128 characters");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Deposit amount must be strictly positive");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        Money depositAmount = Money.of(amount, account.currency());
        Account depositedAccount = accountRepository.deposit(
                accountId, depositAmount, idempotencyKey, clock.instant());
        return AccountView.from(depositedAccount);
    }
}
