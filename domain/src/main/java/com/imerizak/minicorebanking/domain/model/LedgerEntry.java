package com.imerizak.minicorebanking.domain.model;

import java.time.Instant;
import java.util.Objects;

public final class LedgerEntry {

    private final TransactionId transactionId;
    private final LedgerEntryId ledgerEntryId;
    private final Direction direction;
    private final AccountId accountId;
    private final Money amount;
    private final Money balanceAfter;
    private final Instant createdAt;

    private LedgerEntry(TransactionId transactionId, LedgerEntryId ledgerEntryId, Direction direction, AccountId accountId, Money amount, Money balanceAfter, Instant createdAt) {
        this.ledgerEntryId = Objects.requireNonNull(ledgerEntryId, "ledgerEntryId must not be null");
        this.transactionId = Objects.requireNonNull(transactionId, "transactionId must not be null");
        this.accountId = Objects.requireNonNull(accountId, "accountId must not be null");
        this.direction = Objects.requireNonNull(direction, "direction must not be null");
        this.amount = Objects.requireNonNull(amount, "amount");
        this.balanceAfter = Objects.requireNonNull(balanceAfter, "balanceAfter");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        if (amount.isNegative() || amount.equals(Money.zero())) {
            throw new IllegalArgumentException("Ledger entry amount must be strictly positive");
        }
    }

    public static LedgerEntry debit(AccountId accountId, Money amount, Money balanceAfter, Instant now) {
        return debit(TransactionId.generate(), accountId, amount, balanceAfter, now);
    }

    public static LedgerEntry debit(TransactionId transactionId, AccountId accountId, Money amount,
                                    Money balanceAfter, Instant now) {
        return new LedgerEntry(transactionId, LedgerEntryId.generate(), Direction.DEBIT,
                accountId, amount, balanceAfter, now);
    }

    public static LedgerEntry credit(AccountId accountId, Money amount, Money balanceAfter, Instant now) {
        return credit(TransactionId.generate(), accountId, amount, balanceAfter, now);
    }

    public static LedgerEntry credit(TransactionId transactionId, AccountId accountId, Money amount,
                                     Money balanceAfter, Instant now) {
        return new LedgerEntry(transactionId, LedgerEntryId.generate(), Direction.CREDIT,
                accountId, amount, balanceAfter, now);
    }

    public static LedgerEntry reconstitute(TransactionId transactionId, LedgerEntryId ledgerEntryId, AccountId accountId,
                                           Direction direction, Money amount, Money balanceAfter, Instant now) {
        return new LedgerEntry(transactionId, ledgerEntryId, direction, accountId, amount, balanceAfter, now);
    }

    public LedgerEntry reversal(TransactionId reversedTransactionId, Money balanceAfterReversed, Instant now) {
        Direction oppositeDirection = direction ==  Direction.CREDIT ? Direction.DEBIT : Direction.CREDIT;
         return new LedgerEntry(reversedTransactionId, LedgerEntryId.generate(), oppositeDirection, accountId, amount, balanceAfterReversed, now);
    }

    public TransactionId transactionId() {return transactionId;}
    public LedgerEntryId ledgerEntryId() {return ledgerEntryId;}
    public Direction direction() {return direction;}
    public AccountId accountId() {return accountId;}
    public Money amount() {return amount;}
    public Money balanceAfter() {return balanceAfter;}
    public Instant createdAt() {return createdAt;}

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LedgerEntry other)) return false;
        return ledgerEntryId.equals(other.ledgerEntryId);
    }

    @Override
    public int hashCode() {
        return ledgerEntryId.hashCode();
    }
}
