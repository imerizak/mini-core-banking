package com.imerizak.minicorebanking.domain.model;

import com.imerizak.minicorebanking.domain.exception.InsufficientFundsException;
import com.imerizak.minicorebanking.domain.exception.InvalidAccountStateException;

import java.time.Instant;
import java.util.Currency;
import java.util.Objects;

/**
 * Agrégat Account (modèle domaine pur, sans dépendance à la persistance).
 * Le solde est un Money ; la version est transportée pour le verrou optimiste
 * mais gérée par l'infrastructure.
 */
public class Account {

    private final AccountId id;
    private final Iban iban;
    private final String ownerName;
    private final Instant createdAt;
    private final long version;

    private AccountStatus status;
    private Money balance;

    private Account(AccountId id, Iban iban, String ownerName, AccountStatus status,
                    Money balance, long version, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.iban = Objects.requireNonNull(iban, "iban");
        this.ownerName = requireNonBlank(ownerName, "ownerName");
        this.status = Objects.requireNonNull(status, "status");
        this.balance = Objects.requireNonNull(balance, "balance");
        this.version = version;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    public static Account open(Iban iban, String ownerName, Instant now) {
        return new Account(AccountId.generate(), iban, ownerName,
                AccountStatus.OPEN, Money.zero(), 0L, now);
    }

    public static Account reconstitute(AccountId id, Iban iban, String ownerName,
                                       AccountStatus status, Money balance,
                                       long version, Instant createdAt) {
        return new Account(id, iban, ownerName, status, balance, version, createdAt);
    }

    public void credit(Money amount) {
        validateCredit(amount);
        this.balance = balance.plus(amount);
    }

    public void debit(Money amount) {
        validateDebit(amount);
        this.balance = balance.minus(amount);
    }

    void validateCredit(Money amount) {
        requireStatus(AccountStatus.OPEN, "credit");
        requirePositive(amount);
        requireCurrency(amount);
    }

    void validateDebit(Money amount) {
        requireStatus(AccountStatus.OPEN, "debit");
        requirePositive(amount);
        requireCurrency(amount);
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException(iban);
        }
    }

    private void requireCurrency(Money amount) {
        if (!currency().equals(amount.currency())) {
            throw new IllegalArgumentException(
                    "Currency mismatch: " + currency() + " vs " + amount.currency());
        }
    }

    public void freeze() {
        if (status == AccountStatus.CLOSED) {
            throw new InvalidAccountStateException("Cannot freeze a closed account");
        }
        this.status = AccountStatus.FROZEN;
    }

    public void unfreeze() {
        requireStatus(AccountStatus.FROZEN, "unfreeze");
        this.status = AccountStatus.OPEN;
    }

    public void close() {
        if (status == AccountStatus.CLOSED) {
            throw new InvalidAccountStateException("Account already closed");
        }
        if (!balance.equals(Money.zero())) {
            throw new InvalidAccountStateException("Cannot close an account with a non-zero balance");
        }
        this.status = AccountStatus.CLOSED;
    }

    public AccountId id() { return id; }
    public Iban iban() { return iban; }
    public String ownerName() { return ownerName; }
    public Currency currency() { return balance.currency(); }
    public AccountStatus status() { return status; }
    public Money balance() { return balance; }
    public long version() { return version; }
    public Instant createdAt() { return createdAt; }

    private void requireStatus(AccountStatus expected, String operation) {
        if (status != expected) {
            throw new InvalidAccountStateException(
                    "Cannot " + operation + " on account in status " + status);
        }
    }

    private static void requirePositive(Money amount) {
        Objects.requireNonNull(amount, "amount must not be null");
        if (amount.isNegative() || amount.equals(Money.zero())) {
            throw new IllegalArgumentException("Amount must be strictly positive");
        }
    }

    private static String requireNonBlank(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Account other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}