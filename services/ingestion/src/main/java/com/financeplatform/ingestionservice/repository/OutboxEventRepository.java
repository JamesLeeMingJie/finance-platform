package com.financeplatform.ingestionservice.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.financeplatform.ingestionservice.entity.OutboxEvent;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {

  // Spring Data reads the method name: top 100 rows where published_at IS NULL,
  // oldest first, so events are sent roughly in the order they were created.
  List<OutboxEvent> findTop100ByPublishedAtIsNullOrderByCreatedAtAsc();
}
