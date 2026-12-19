package com.financeplatform.ingestionservice.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.financeplatform.ingestionservice.config.KafkaTopicConfig;
import com.financeplatform.ingestionservice.dto.CreateTransactionRequest;
import com.financeplatform.ingestionservice.dto.TransactionResponse;
import com.financeplatform.ingestionservice.entity.OutboxEvent;
import com.financeplatform.ingestionservice.entity.Transaction;
import com.financeplatform.ingestionservice.event.TransactionIngested;
import com.financeplatform.ingestionservice.repository.OutboxEventRepository;
import com.financeplatform.ingestionservice.repository.TransactionRepository;

import tools.jackson.databind.json.JsonMapper;

/**
 * Business logic for creating transactions.
 *
 * Rules implemented here:
 * 1. Idempotent: the same Idempotency-Key never creates two rows.
 * 2. Outbox: the transaction row and its event row are saved in ONE database
 * transaction, so we can never save a transaction without recording its event.
 * A separate relay (OutboxRelay) delivers the event to Kafka afterwards.
 */
@Service
public class TransactionService {

  private final TransactionRepository repository;
  private final OutboxEventRepository outboxRepository;
  private final TransactionTemplate transactionTemplate;
  private final JsonMapper jsonMapper;

  public TransactionService(TransactionRepository repository,
      OutboxEventRepository outboxRepository,
      TransactionTemplate transactionTemplate,
      JsonMapper jsonMapper) {
    this.repository = repository;
    this.outboxRepository = outboxRepository;
    this.transactionTemplate = transactionTemplate;
    this.jsonMapper = jsonMapper;
  }

  /**
   * What the controller needs to know: the data, and whether a new row was
   * created.
   */
  public record CreationResult(TransactionResponse transaction, boolean created) {
  }

  // Still not @Transactional on the method itself: we open the database
  // transaction
  // explicitly around the two inserts, so a unique-key failure rolls back cleanly
  // and the re-read below runs in a fresh transaction.
  public CreationResult create(String idempotencyKey, CreateTransactionRequest request) {

    // 1. Fast path: key already seen, return the stored transaction.
    Optional<Transaction> existing = repository.findByIdempotencyKey(idempotencyKey);
    if (existing.isPresent()) {
      return new CreationResult(TransactionResponse.from(existing.get()), false);
    }

    // 2. New key: build the entity and its outbox event.
    Transaction transaction = new Transaction(
        UUID.randomUUID(),
        idempotencyKey,
        request.accountId(),
        request.amount(),
        request.currency(),
        request.merchant(),
        request.occurredAt());
    OutboxEvent outboxEvent = buildOutboxEvent(transaction);

    try {
      // 3. ONE database transaction: both rows are saved, or neither is.
      transactionTemplate.executeWithoutResult(status -> {
        repository.saveAndFlush(transaction);
        outboxRepository.save(outboxEvent);
      });
    } catch (DataIntegrityViolationException e) {
      // 4. Race: another request with the same key won. The whole transaction
      // (including our outbox row) was rolled back, so no duplicate event.
      Transaction winner = repository.findByIdempotencyKey(idempotencyKey)
          .orElseThrow(() -> e); // not a duplicate key after all, so rethrow
      return new CreationResult(TransactionResponse.from(winner), false);
    }

    return new CreationResult(TransactionResponse.from(transaction), true);
  }

  private OutboxEvent buildOutboxEvent(Transaction transaction) {
    TransactionIngested event = TransactionIngested.from(transaction);
    String payload = jsonMapper.writeValueAsString(event);
    return OutboxEvent.create(
        KafkaTopicConfig.TRANSACTIONS_INGESTED_TOPIC,
        transaction.getAccountId(), // Kafka key: keeps one account's events in order
        "TransactionIngested",
        payload);
  }
}
