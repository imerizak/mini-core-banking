package com.imerizak.minicorebanking;

import com.imerizak.minicorebanking.domain.model.Account;
import com.imerizak.minicorebanking.domain.model.AccountId;
import com.imerizak.minicorebanking.domain.model.AccountStatus;
import com.imerizak.minicorebanking.domain.model.Iban;
import com.imerizak.minicorebanking.domain.model.Money;
import com.imerizak.minicorebanking.domain.exception.IdempotencyKeyConflictException;
import com.imerizak.minicorebanking.persistence.entity.AccountDepositJpaEntity;
import com.imerizak.minicorebanking.persistence.entity.AccountJpaEntity;
import com.imerizak.minicorebanking.persistence.mapper.AccountDomainEntityMapper;
import com.imerizak.minicorebanking.persistence.repository.AccountDepositJpaRepository;
import com.imerizak.minicorebanking.persistence.repository.AccountJpaRepository;
import com.imerizak.minicorebanking.persistence.repository.AccountWithdrawJpaRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JpaAccountDepositTest {

    private static final Instant NOW = Instant.parse("2026-12-17T12:00:00Z");
    private static final AccountId ACCOUNT_ID =
            AccountId.of("f95cbb18-52fc-4ed1-b944-2f57d81011a0");

    @Test
    void repeatedDepositWithSameKeyDoesNotCreditTwice() {
        AccountJpaRepository accounts = mock(AccountJpaRepository.class);
        AccountDepositJpaRepository deposits = mock(AccountDepositJpaRepository.class);
        AccountWithdrawJpaRepository accountWithdraws = mock(AccountWithdrawJpaRepository.class);
        AccountJpaEntity entity = new AccountJpaEntity(
                ACCOUNT_ID.value(),
                Iban.fromSequence(1).value(),
                "Test owner",
                AccountStatus.OPEN,
                new BigDecimal("10.00"),
                "EUR",
                0L,
                NOW);
        AtomicReference<AccountDepositJpaEntity> savedDeposit = new AtomicReference<>();
        when(accounts.findByIdForUpdate(ACCOUNT_ID.value())).thenReturn(Optional.of(entity));
        when(deposits.findByAccountIdAndIdempotencyKey(ACCOUNT_ID.value(), "deposit-key"))
                .thenAnswer(invocation -> Optional.ofNullable(savedDeposit.get()));
        when(deposits.save(any(AccountDepositJpaEntity.class))).thenAnswer(invocation -> {
            AccountDepositJpaEntity deposit = invocation.getArgument(0);
            savedDeposit.set(deposit);
            return deposit;
        });

        JpaAccountRepository repository = new JpaAccountRepository(
                accounts, deposits, accountWithdraws, new AccountDomainEntityMapper());
        Money amount = Money.of(new BigDecimal("25.50"), Currency.getInstance("EUR"));

        Account firstResult = repository.deposit(ACCOUNT_ID, amount, "deposit-key", NOW);
        entity.updateFromDomain(Account.reconstitute(
                ACCOUNT_ID,
                Iban.fromSequence(1),
                "Test owner",
                AccountStatus.OPEN,
                Money.of(new BigDecimal("50.00"), Currency.getInstance("EUR")),
                1L,
                NOW));
        Account repeatedResult = repository.deposit(ACCOUNT_ID, amount, "deposit-key", NOW);

        assertEquals(new BigDecimal("35.50"), firstResult.balance().amount());
        assertEquals(new BigDecimal("35.50"), repeatedResult.balance().amount());
        assertEquals(new BigDecimal("50.00"), entity.getBalance());
        assertThrows(IdempotencyKeyConflictException.class,
                () -> repository.deposit(
                        ACCOUNT_ID,
                        Money.of(new BigDecimal("26.00"), Currency.getInstance("EUR")),
                        "deposit-key",
                        NOW));
        assertEquals(new BigDecimal("50.00"), entity.getBalance());
        verify(deposits, times(1)).save(any(AccountDepositJpaEntity.class));
    }
}
