package com.financeplatform.ingestionservice.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * One row = one event waiting to be delivered to Kafka.
 * It is written in the same database transaction as the business data,
 * so "transaction saved" and "event recorded" always happen together.
 */
@Entity
@Table(name = "outbox_events")
public class OutboxEvent {

  @Id
  private UUID id;

  @Column(name = "aggregate_id", nullable = false)
  private String aggregateId;

  @Column(nullable = false)
  private String topic;

  @Column(name = "event_type", nullable = false)
  private String eventType;

  @Column(nullable = false)
  private String payload;

  // Filled in by the database default (now())
  @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
  private Instant createdAt;

  @Column(name = "published_at")
  private Instant publishedAt;

  protected OutboxEvent() {
  }

  private OutboxEvent(UUID id, String aggregateId, String topic, String eventType, String payload) {
    this.id = id;
    this.aggregateId = aggregateId;
    this.topic = topic;
    this.eventType = eventType;
    this.payload = payload;
  }

  public static OutboxEvent create(String topic, String aggregateId, String eventType, String payload) {
    return new OutboxEvent(UUID.randomUUID(), aggregateId, topic, eventType, payload);
  }

  public void markPublished(Instant when) {
    this.publishedAt = when;
  }

  public UUID getId() {
    return id;
  }

  public String getAggregateId() {
    return aggregateId;
  }

  public String getTopic() {
    return topic;
  }

  public String getEventType() {
    return eventType;
  }

  public String getPayload() {
    return payload;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getPublishedAt() {
    return publishedAt;
  }
}
