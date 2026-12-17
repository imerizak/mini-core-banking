package com.imerizak.minicorebanking;

import com.imerizak.minicorebanking.domain.exception.AccountNotFoundException;
import com.imerizak.minicorebanking.domain.exception.IdempotencyKeyConflictException;
import com.imerizak.minicorebanking.domain.model.Account;
import com.imerizak.minicorebanking.domain.model.AccountId;
import com.imerizak.minicorebanking.domain.model.Money;
import com.imerizak.minicorebanking.domain.repository.AccountRepository;
import com.imerizak.minicorebanking.persistence.entity.AccountDepositJpaEntity;
import com.imerizak.minicorebanking.persistence.entity.AccountJpaEntity;
import com.imerizak.minicorebanking.persistence.entity.AccountWithdrawJpaEntity;
import com.imerizak.minicorebanking.persistence.mapper.AccountDomainEntityMapper;
import com.imerizak.minicorebanking.persistence.repository.AccountDepositJpaRepository;
import com.imerizak.minicorebanking.persistence.repository.AccountJpaRepository;
import com.imerizak.minicorebanking.persistence.repository.AccountWithdrawJpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public class JpaAccountRepository implements AccountRepository {

    private final AccountJpaRepository accountJpaRepository;
    private final AccountDepositJpaRepository accountDepositJpaRepository;
    private final AccountWithdrawJpaRepository accountWithdrawJpaRepository;
    private final AccountDomainEntityMapper mapper;

    public JpaAccountRepository(AccountJpaRepository accountJpaRepository,
                                AccountDepositJpaRepository accountDepositJpaRepository, AccountWithdrawJpaRepository accountWithdrawJpaRepository,
                                AccountDomainEntityMapper mapper) {
        this.accountJpaRepository = accountJpaRepository;
        this.accountDepositJpaRepository = accountDepositJpaRepository;
        this.accountWithdrawJpaRepository = accountWithdrawJpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Account save(Account account) {
        AccountJpaEntity entity = accountJpaRepository.save(mapper.fromDomain(account));
        return mapper.toDomain(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Account> findById(AccountId id) {
        return accountJpaRepository.findById(id.value())
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Account> findAll() {
        return accountJpaRepository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public Account deposit(AccountId accountId, Money amount, String idempotencyKey, Instant createdAt) {
        AccountJpaEntity accountEntity = accountJpaRepository.findByIdForUpdate(accountId.value())
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        Optional<AccountDepositJpaEntity> previousDeposit =
                accountDepositJpaRepository.findByAccountIdAndIdempotencyKey(accountId.value(), idempotencyKey);
        if (previousDeposit.isPresent()) {
            AccountDepositJpaEntity previous = previousDeposit.get();
            if (previous.getAmount().compareTo(amount.amount()) != 0) {
                throw new IdempotencyKeyConflictException(idempotencyKey);
            }
            Account currentAccount = mapper.toDomain(accountEntity);
            return Account.reconstitute(
                    currentAccount.id(),
                    currentAccount.iban(),
                    currentAccount.ownerName(),
                    currentAccount.status(),
                    Money.of(previous.getBalanceAfter(), currentAccount.currency()),
                    currentAccount.version(),
                    currentAccount.createdAt());
        }

        Account account = mapper.toDomain(accountEntity);
        account.credit(amount);
        accountEntity.updateFromDomain(account);
        accountDepositJpaRepository.save(new AccountDepositJpaEntity(
                accountId.value(),
                idempotencyKey,
                amount.amount(),
                account.balance().amount(),
                createdAt));
        return account;
    }

    @Override
    @Transactional
    public Account withdraw(AccountId accountId, Money amount, String idempotencyKey, Instant createdAt) {
        AccountJpaEntity accountEntity = accountJpaRepository.findByIdForUpdate(accountId.value())
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        Optional<AccountWithdrawJpaEntity> previousWithdrawal =
                accountWithdrawJpaRepository.findByAccountIdAndIdempotencyKey(accountId.value(), idempotencyKey);
        if (previousWithdrawal.isPresent()) {
            AccountWithdrawJpaEntity previous = previousWithdrawal.get();
            if (previous.getAmount().compareTo(amount.amount()) != 0) {
                throw new IdempotencyKeyConflictException(idempotencyKey);
            }
            Account currentAccount = mapper.toDomain(accountEntity);
            return Account.reconstitute(
                    currentAccount.id(),
                    currentAccount.iban(),
                    currentAccount.ownerName(),
                    currentAccount.status(),
                    Money.of(previous.getBalanceAfter(), currentAccount.currency()),
                    currentAccount.version(),
                    currentAccount.createdAt());
        }

        Account account = mapper.toDomain(accountEntity);
        account.debit(amount);
        accountEntity.updateFromDomain(account);
        accountWithdrawJpaRepository.save(new AccountWithdrawJpaEntity(
                accountId.value(),
                idempotencyKey,
                amount.amount(),
                account.balance().amount(),
                createdAt));
        return account;
    }

}
