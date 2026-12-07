CREATE TABLE events (
    id             uuid         PRIMARY KEY,
    event_id       varchar(100) NOT NULL,
    event_type     varchar(100) NOT NULL,
    source         varchar(100) NOT NULL,
    payload        jsonb        NOT NULL,
    correlation_id varchar(128),
    occurred_at    timestamptz  NOT NULL,
    received_at    timestamptz  NOT NULL,
    status         varchar(20)  NOT NULL,
    updated_at     timestamptz  NOT NULL,
    CONSTRAINT chk_events_status CHECK (status IN ('RECEIVED', 'PUBLISHED', 'DISPATCHED', 'NO_SUBSCRIBERS'))
);

CREATE INDEX idx_events_received_at ON events (received_at DESC);
CREATE INDEX idx_events_type_received_at ON events (event_type, received_at DESC);
CREATE INDEX idx_events_correlation_id ON events (correlation_id);

CREATE TRIGGER trg_events_updated_at
    BEFORE UPDATE ON events
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
