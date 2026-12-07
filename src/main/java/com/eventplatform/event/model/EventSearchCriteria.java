package com.eventplatform.event.model;

import java.time.Instant;

public record EventSearchCriteria(
        String eventType,
        String source,
        EventStatus status,
        String correlationId,
        Instant from,
        Instant to
) {
}
