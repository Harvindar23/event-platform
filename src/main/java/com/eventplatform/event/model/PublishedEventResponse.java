package com.eventplatform.event.model;

import java.time.Instant;
import java.util.UUID;

public record PublishedEventResponse(
        UUID id,
        String eventId,
        EventStatus status,
        Instant receivedAt,
        boolean duplicate
) {
}
