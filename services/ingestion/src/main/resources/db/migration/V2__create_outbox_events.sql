CREATE TABLE outbox_events (
    id            UUID         PRIMARY KEY,
    aggregate_id  VARCHAR(100) NOT NULL,   -- becomes the Kafka message key (account id)
    topic         VARCHAR(200) NOT NULL,
    event_type    VARCHAR(100) NOT NULL,
    payload       TEXT         NOT NULL,   -- the event as JSON, sent to Kafka as-is
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    published_at  TIMESTAMPTZ              -- NULL until Kafka has confirmed the event
);

-- Small index covering only unpublished rows: the relay's query stays fast
CREATE INDEX idx_outbox_unpublished
    ON outbox_events (created_at)
    WHERE published_at IS NULL;
