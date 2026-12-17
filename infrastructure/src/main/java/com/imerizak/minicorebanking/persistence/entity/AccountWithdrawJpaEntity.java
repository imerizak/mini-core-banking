package com.imerizak.minicorebanking.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "account_withdrawels",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_account_withdrawels_account_idempotency_key",
                columnNames = {"account_id", "idempotency_key"}))
public class AccountWithdrawJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "account_id", nullable = false, updatable = false)
    private UUID accountId;

    @Column(name = "idempotency_key", nullable = false, length = 128, updatable = false)
    private String idempotencyKey;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal amount;

    @Column(name = "balance_after", nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal balanceAfter;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected AccountWithdrawJpaEntity() {
    }

    public AccountWithdrawJpaEntity(UUID accountId, String idempotencyKey, BigDecimal amount,
                                    BigDecimal balanceAfter, Instant createdAt) {
        this.id = UUID.randomUUID();
        this.accountId = accountId;
        this.idempotencyKey = idempotencyKey;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.createdAt = createdAt;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }
}
