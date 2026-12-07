package com.eventplatform.event.model;

import java.time.Instant;
import java.util.UUID;

public record EventStatusResponse(
        UUID id,
        String eventId,
        EventStatus status,
        Instant receivedAt,
        Instant updatedAt
) {
}
