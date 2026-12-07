package com.financeplatform.ingestionservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Declares the topics this service publishes to.
 * Spring Boot's KafkaAdmin creates any missing NewTopic beans at startup.
 */
@Configuration
public class KafkaTopicConfig {

  // Naming: <domain>.<event>.<version>. The version lets us evolve the format
  // later.
  public static final String TRANSACTIONS_INGESTED_TOPIC = "transactions.ingested.v1";

  @Bean
  public NewTopic transactionsIngestedTopic() {
    return TopicBuilder.name(TRANSACTIONS_INGESTED_TOPIC)
        .partitions(3) // lets up to 3 consumers in one group work in parallel
        .replicas(1) // we only have one local broker
        .build();
  }
}
