ALTER TABLE events
    ADD CONSTRAINT uq_events_source_event_id UNIQUE (source, event_id);

CREATE TABLE outbox_events (
    id             bigserial     PRIMARY KEY,
    aggregate_type varchar(50)   NOT NULL,
    aggregate_id   uuid          NOT NULL,
    topic          varchar(200)  NOT NULL,
    message_key    varchar(200)  NOT NULL,
    payload        text          NOT NULL,
    correlation_id varchar(128),
    attempts       integer       NOT NULL DEFAULT 0,
    last_error     varchar(1000),
    created_at     timestamptz   NOT NULL DEFAULT now(),
    published_at   timestamptz
);

CREATE INDEX idx_outbox_events_unpublished ON outbox_events (id) WHERE published_at IS NULL;
