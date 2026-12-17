package com.imerizak.minicorebanking.persistence.entity;

import com.imerizak.minicorebanking.domain.model.Account;
import com.imerizak.minicorebanking.domain.model.AccountStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.Check;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "accounts")
@Check(constraints = "balance >= 0")
public final class AccountJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "iban", nullable = false, unique = true, length = 34)
    private String iban;

    @Column(name = "owner_name", nullable = false, length = 255)
    private String ownerName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private AccountStatus status;

    @Column(name = "balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public AccountJpaEntity() {}

    public AccountJpaEntity(UUID id, String iban, String ownerName, AccountStatus status,
                             BigDecimal balance, String currency, long version, Instant createdAt) {
        this.id = id;
        this.iban = iban;
        this.ownerName = ownerName;
        this.status = status;
        this.balance = balance;
        this.currency = currency;
        this.version = version;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public String getIban() { return iban; }
    public String getOwnerName() { return ownerName; }
    public AccountStatus getStatus() { return status; }
    public BigDecimal getBalance() { return balance; }
    public String getCurrency() { return currency; }
    public long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }

    public void updateFromDomain(Account account) {
        if (!id.equals(account.id().value())) {
            throw new IllegalArgumentException("Cannot update an account entity with a different account");
        }
        this.status = account.status();
        this.balance = account.balance().amount();
    }
}
