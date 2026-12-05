package com.financeplatform.ingestionservice.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entity = a Java class mapped to a database table (like a Prisma model).
 * Each instance represents one row. It belongs to the persistence layer only:
 * it is never returned directly from the API (that is what DTOs are for).
 */
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    private UUID id;

    @Column(name = "idempotency_key", nullable = false, unique = true)
    private String idempotencyKey;

    @Column(name = "account_id", nullable = false)
    private String accountId;

    // BigDecimal, never double: exact decimal arithmetic for money
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    private String merchant;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    // Filled in by the database default (now()), so Java never writes it
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Instant createdAt;

    // JPA requires a no-argument constructor (protected keeps it out of normal use)
    protected Transaction() {
    }

    public Transaction(UUID id, String idempotencyKey, String accountId,
            BigDecimal amount, String currency, String merchant,
            Instant occurredAt) {
        this.id = id;
        this.idempotencyKey = idempotencyKey;
        this.accountId = accountId;
        this.amount = amount;
        this.currency = currency;
        this.merchant = merchant;
        this.occurredAt = occurredAt;
    }

    public UUID getId() {
        return id;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getAccountId() {
        return accountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getMerchant() {
        return merchant;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
