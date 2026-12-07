package com.eventplatform.event.repository;

import com.eventplatform.event.model.Event;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class EventWriteRepository {

    private static final String INSERT_IF_ABSENT = """
            INSERT INTO events (id, event_id, event_type, source, payload, correlation_id,
                                occurred_at, received_at, status, updated_at)
            VALUES (:id, :eventId, :eventType, :source, CAST(:payload AS jsonb), :correlationId,
                    :occurredAt, :receivedAt, :status, :receivedAt)
            ON CONFLICT (source, event_id) DO NOTHING
            RETURNING id
            """;

    private final JdbcClient jdbcClient;

    public EventWriteRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public Optional<UUID> insertIfAbsent(Event event) {
        return jdbcClient.sql(INSERT_IF_ABSENT)
                .param("id", event.getId())
                .param("eventId", event.getEventId())
                .param("eventType", event.getEventType())
                .param("source", event.getSource())
                .param("payload", event.getPayload())
                .param("correlationId", event.getCorrelationId())
                .param("occurredAt", toOffsetDateTime(event.getOccurredAt()))
                .param("receivedAt", toOffsetDateTime(event.getReceivedAt()))
                .param("status", event.getStatus().name())
                .query(UUID.class)
                .optional();
    }

    private OffsetDateTime toOffsetDateTime(Instant instant) {
        return OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
}
