package com.imerizak.minicorebanking.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class Transfer {

    private final TransactionId id;
    private final String idempotencyKey;
    private final AccountId fromAccountId;
    private final AccountId toAccountId;
    private final Money amount;
    private final Instant createdAt;

    private TransferStatus status;
    private String reason;

    private Transfer(String idempotencyKey, AccountId fromAccountId, AccountId toAccountId,
                     Money amount, Instant createdAt) {
        this.id = TransactionId.generate();
        this.idempotencyKey = requireNonBlank(idempotencyKey, "idempotencyKey");
        this.fromAccountId = Objects.requireNonNull(fromAccountId, "fromAccountId");
        this.toAccountId = Objects.requireNonNull(toAccountId, "toAccountId");
        this.amount = Objects.requireNonNull(amount, "amount");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        if (amount.isNegative() || amount.equals(Money.zero())) {
            throw new IllegalArgumentException("Transfer amount must be strictly positive");
        }
        this.status = TransferStatus.PENDING;
        if (fromAccountId.equals(toAccountId)) {
            reject("Source and destination accounts must differ");
        }
    }

    public static Transfer create(String idempotencyKey, Account fromAccount, Account toAccount,
                                  Money amount, Instant now) {
        Objects.requireNonNull(fromAccount, "fromAccount");
        Objects.requireNonNull(toAccount, "toAccount");
        return new Transfer(idempotencyKey, fromAccount.id(), toAccount.id(), amount, now);
    }

    /**
     * Applies the transfer once and returns its balanced debit and credit entries.
     * Business-rule failures reject the transfer without changing either account.
     */
    public List<LedgerEntry> execute(Account fromAccount, Account toAccount, Instant now) {
        Objects.requireNonNull(fromAccount, "fromAccount");
        Objects.requireNonNull(toAccount, "toAccount");
        Objects.requireNonNull(now, "now");
        if (status == TransferStatus.REJECTED) {
            return List.of();
        }
        if (status != TransferStatus.PENDING) {
            throw new IllegalStateException("Only a pending transfer can be executed");
        }
        if (!fromAccount.id().equals(fromAccountId) || !toAccount.id().equals(toAccountId)) {
            throw new IllegalArgumentException("Accounts do not match this transfer");
        }

        if (fromAccount.id().equals(toAccount.id())) {
            reject("Source and destination accounts must differ");
            return List.of();
        }
        if (fromAccount.status() != AccountStatus.OPEN) {
            reject("Source account is not open");
            return List.of();
        }
        if (toAccount.status() != AccountStatus.OPEN) {
            reject("Destination account is not open");
            return List.of();
        }
        if (!fromAccount.currency().equals(toAccount.currency())
                || !fromAccount.currency().equals(amount.currency())) {
            reject("Transfer currency does not match both accounts");
            return List.of();
        }
        if (fromAccount.balance().compareTo(amount) < 0) {
            reject("Insufficient funds");
            return List.of();
        }

        fromAccount.validateDebit(amount);
        toAccount.validateCredit(amount);
        fromAccount.debit(amount);
        toAccount.credit(amount);

        LedgerEntry debit = LedgerEntry.debit(id, fromAccountId, amount, fromAccount.balance(), now);
        LedgerEntry credit = LedgerEntry.credit(id, toAccountId, amount, toAccount.balance(), now);
        status = TransferStatus.COMPLETED;
        return List.of(debit, credit);
    }

    private void reject(String reason) {
        this.status = TransferStatus.REJECTED;
        this.reason = reason;
    }

    private static String requireNonBlank(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }

    public TransactionId id() { return id; }
    public String idempotencyKey() { return idempotencyKey; }
    public AccountId fromAccountId() { return fromAccountId; }
    public AccountId toAccountId() { return toAccountId; }
    public Money amount() { return amount; }
    public TransferStatus status() { return status; }
    public String reason() { return reason; }
    public Instant createdAt() { return createdAt; }
}
