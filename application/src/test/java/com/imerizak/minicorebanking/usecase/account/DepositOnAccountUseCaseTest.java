package com.imerizak.minicorebanking.usecase.account;

import com.imerizak.minicorebanking.domain.model.Account;
import com.imerizak.minicorebanking.domain.model.AccountId;
import com.imerizak.minicorebanking.domain.model.Iban;
import com.imerizak.minicorebanking.domain.model.Money;
import com.imerizak.minicorebanking.domain.repository.AccountRepository;
import com.imerizak.minicorebanking.dto.result.AccountView;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Currency;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DepositOnAccountUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-12-17T12:00:00Z");

    @Test
    void depositsAmountAndPassesIdempotencyKeyToRepository() {
        Account account = Account.open(Iban.fromSequence(1), "Test owner", NOW);
        RecordingAccountRepository repository = new RecordingAccountRepository(account);
        DepositOnAccountUseCase useCase = new DepositOnAccountUseCase(
                repository, Clock.fixed(NOW, ZoneOffset.UTC));

        AccountView result = useCase.execute(account.id(), new BigDecimal("25.50"), "deposit-123");

        assertEquals(new BigDecimal("25.50"), repository.depositAmount.amount());
        assertEquals(Currency.getInstance("EUR"), repository.depositAmount.currency());
        assertEquals("deposit-123", repository.idempotencyKey);
        assertEquals(NOW, repository.createdAt);
        assertEquals(new BigDecimal("25.50"), result.balance().amount());
    }

    @Test
    void rejectsNonPositiveAmountBeforeCallingRepositoryDeposit() {
        Account account = Account.open(Iban.fromSequence(1), "Test owner", NOW);
        RecordingAccountRepository repository = new RecordingAccountRepository(account);
        DepositOnAccountUseCase useCase = new DepositOnAccountUseCase(
                repository, Clock.fixed(NOW, ZoneOffset.UTC));

        assertThrows(IllegalArgumentException.class,
                () -> useCase.execute(account.id(), BigDecimal.ZERO, "deposit-123"));
        assertEquals(0, repository.depositCalls);
    }

    @Test
    void rejectsAmountsWithMoreThanTwoDecimalPlaces() {
        Account account = Account.open(Iban.fromSequence(1), "Test owner", NOW);
        RecordingAccountRepository repository = new RecordingAccountRepository(account);
        DepositOnAccountUseCase useCase = new DepositOnAccountUseCase(
                repository, Clock.fixed(NOW, ZoneOffset.UTC));

        assertThrows(IllegalArgumentException.class,
                () -> useCase.execute(account.id(), new BigDecimal("1.001"), "deposit-123"));
        assertEquals(0, repository.depositCalls);
    }

    private static final class RecordingAccountRepository implements AccountRepository {
        private final Account account;
        private Money depositAmount;
        private String idempotencyKey;
        private Instant createdAt;
        private int depositCalls;

        private RecordingAccountRepository(Account account) {
            this.account = account;
        }

        @Override
        public Account save(Account account) {
            return account;
        }

        @Override
        public Optional<Account> findById(AccountId id) {
            return account.id().equals(id) ? Optional.of(account) : Optional.empty();
        }

        @Override
        public List<Account> findAll() {
            return List.of(account);
        }

        @Override
        public Account deposit(AccountId accountId, Money amount, String idempotencyKey, Instant createdAt) {
            depositCalls++;
            this.depositAmount = amount;
            this.idempotencyKey = idempotencyKey;
            this.createdAt = createdAt;
            account.credit(amount);
            return account;
        }

        @Override
        public Account withdraw(AccountId accountId, Money amount, String idempotencyKey, Instant createdAt) {
            return null;
        }
    }
}
