package com.financeplatform.ingestionservice.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.financeplatform.ingestionservice.dto.CreateTransactionRequest;
import com.financeplatform.ingestionservice.dto.TransactionResponse;
import com.financeplatform.ingestionservice.entity.Transaction;
import com.financeplatform.ingestionservice.event.TransactionIngested;
import com.financeplatform.ingestionservice.messaging.TransactionEventPublisher;
import com.financeplatform.ingestionservice.repository.TransactionRepository;

/**
 * Service = the business logic layer.
 * Rule implemented here: creating a transaction is idempotent. Sending the
 * same Idempotency-Key twice must never create two rows.
 *
 * Spring creates one instance of this class and injects the repository
 * through the constructor (dependency injection).
 */
@Service
public class TransactionService {

  private final TransactionRepository repository;
  private final TransactionEventPublisher eventPublisher;

  public TransactionService(TransactionRepository repository, TransactionEventPublisher eventPublisher) {
    this.repository = repository;
    this.eventPublisher = eventPublisher;
  }

  /**
   * What the controller needs to know: the data, and whether a new row was
   * created.
   */
  public record CreationResult(TransactionResponse transaction, boolean created) {
  }

  // Deliberately NOT @Transactional. See the notes in the chat: if the insert
  // fails on the unique key, we need a fresh database transaction to re-read the
  // row.
  public CreationResult create(String idempotencyKey, CreateTransactionRequest request) {

    // 1. Fast path: we have already seen this key, so return the stored
    // transaction.
    Optional<Transaction> existing = repository.findByIdempotencyKey(idempotencyKey);
    if (existing.isPresent()) {
      return new CreationResult(TransactionResponse.from(existing.get()), false);
    }

    // 2. New key: build the entity. We generate the UUID in Java.
    Transaction transaction = new Transaction(
        UUID.randomUUID(),
        idempotencyKey,
        request.accountId(),
        request.amount(),
        request.currency(),
        request.merchant(),
        request.occurredAt());

    try {
      // saveAndFlush sends the INSERT now, so a unique-key violation surfaces here
      repository.saveAndFlush(transaction);
    } catch (DataIntegrityViolationException e) {
      // 3. Race condition: another request with the same key inserted between
      // our check and our insert. The database's UNIQUE constraint stopped us,
      // so return the row that won.
      Transaction winner = repository.findByIdempotencyKey(idempotencyKey)
          .orElseThrow(() -> e); // not a duplicate key after all, so rethrow
      return new CreationResult(TransactionResponse.from(winner), false);
    }

    eventPublisher.publish(TransactionIngested.from(transaction));

    return new CreationResult(TransactionResponse.from(transaction), true);
  }
}
