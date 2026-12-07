package com.eventplatform.event.model;

import com.fasterxml.jackson.annotation.JsonRawValue;
import java.time.Instant;
import java.util.UUID;

public record EventMessage(
        UUID id,
        String eventId,
        String eventType,
        String source,
        @JsonRawValue String payload,
        Instant timestamp,
        String correlationId,
        Instant receivedAt
) {
}
