package com.financeplatform.ingestionservice.messaging;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.financeplatform.ingestionservice.entity.OutboxEvent;
import com.financeplatform.ingestionservice.repository.OutboxEventRepository;

/**
 * The relay: every second it looks for outbox rows that have not been
 * published,
 * sends them to Kafka, and marks them published once Kafka has confirmed
 * receipt.
 * If Kafka is down, rows simply stay unpublished and are retried on the next
 * run.
 */
@Component
public class OutboxRelay {

  private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

  private final OutboxEventRepository repository;
  private final KafkaTemplate<String, String> kafkaTemplate;

  public OutboxRelay(OutboxEventRepository repository, KafkaTemplate<String, String> kafkaTemplate) {
    this.repository = repository;
    this.kafkaTemplate = kafkaTemplate;
  }

  // fixedDelay: wait 5 seconds AFTER the previous run finishes, so runs never overlap
  @Scheduled(fixedDelay = 5000)
  public void publishPending() {
    List<OutboxEvent> pending = repository.findTop100ByPublishedAtIsNullOrderByCreatedAtAsc();

    for (OutboxEvent event : pending) {
      try {
        // .get() waits for Kafka's acknowledgement, so we only mark the row
        // as published after the broker has really stored the message.
        kafkaTemplate.send(event.getTopic(), event.getAggregateId(), event.getPayload())
            .get(5, TimeUnit.SECONDS);

        event.markPublished(Instant.now());
        repository.save(event);
        log.info("Published outbox event {} ({})", event.getId(), event.getEventType());

      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        return;
      } catch (Exception e) {
        // Stop here and retry on the next run. Stopping (instead of skipping)
        // keeps events in order.
        log.warn("Could not publish outbox event {}; will retry", event.getId(), e);
        return;
      }
    }
  }
}
