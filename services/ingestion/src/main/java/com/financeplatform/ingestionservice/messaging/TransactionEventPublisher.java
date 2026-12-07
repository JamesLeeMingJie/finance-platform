package com.financeplatform.ingestionservice.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.financeplatform.ingestionservice.config.KafkaTopicConfig;
import com.financeplatform.ingestionservice.event.TransactionIngested;

/**
 * Sends TransactionIngested events to Kafka.
 * KafkaTemplate is Spring's producer helper (configured from
 * application.properties).
 */
@Component
public class TransactionEventPublisher {

  private static final Logger log = LoggerFactory.getLogger(TransactionEventPublisher.class);

  private final KafkaTemplate<String, TransactionIngested> kafkaTemplate;

  public TransactionEventPublisher(KafkaTemplate<String, TransactionIngested> kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
  }

  public void publish(TransactionIngested event) {
    // The key decides the partition: the same account always goes to the same
    // partition, so one account's events stay in order.
    kafkaTemplate.send(KafkaTopicConfig.TRANSACTIONS_INGESTED_TOPIC, event.accountId(), event)
        .whenComplete((result, error) -> {
          if (error != null) {
            log.error("Failed to publish event {}", event.eventId(), error);
          } else {
            log.info("Published event {} to partition {} offset {}",
                event.eventId(),
                result.getRecordMetadata().partition(),
                result.getRecordMetadata().offset());
          }
        });
  }
}
