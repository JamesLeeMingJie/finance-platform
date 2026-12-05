package com.financeplatform.ingestionservice.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.financeplatform.ingestionservice.entity.Transaction;

/**
 * The shape of the JSON we send back to clients.
 * It is deliberately separate from the Transaction entity, so database
 * changes never silently change our public API.
 *
 * createdAt is left out for now: the database fills it in, so the entity
 * does not have it immediately after save(). We will add it later.
 */
public record TransactionResponse(
		UUID id,
		String accountId,
		BigDecimal amount,
		String currency,
		String merchant,
		Instant occurredAt) {

	// Converts an entity into its response shape (a pure mapping function)
	public static TransactionResponse from(Transaction transaction) {
		return new TransactionResponse(
				transaction.getId(),
				transaction.getAccountId(),
				transaction.getAmount(),
				transaction.getCurrency(),
				transaction.getMerchant(),
				transaction.getOccurredAt());
	}
}
