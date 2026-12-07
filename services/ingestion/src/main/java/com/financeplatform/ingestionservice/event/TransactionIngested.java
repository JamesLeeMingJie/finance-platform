package com.financeplatform.ingestionservice.event;

import com.financeplatform.ingestionservice.entity.Transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * The event other services will consume. It is a contract: once other services
 * depend on it, changing it needs care, which is why it carries a
 * schemaVersion.
 *
 * eventId unique id of this event, so consumers can detect duplicates
 * schemaVersion version of this event's format
 * eventTime when the event was created
 * occurredAt when the transaction itself happened
 */
public record TransactionIngested(
    UUID eventId,
    int schemaVersion,
    Instant eventTime,
    UUID transactionId,
    String accountId,
    BigDecimal amount,
    String currency,
    String merchant,
    Instant occurredAt) {

  public static final int SCHEMA_VERSION = 1;

  public static TransactionIngested from(Transaction transaction) {
    return new TransactionIngested(
        UUID.randomUUID(),
        SCHEMA_VERSION,
        Instant.now(),
        transaction.getId(),
        transaction.getAccountId(),
        transaction.getAmount(),
        transaction.getCurrency(),
        transaction.getMerchant(),
        transaction.getOccurredAt());
  }
}
