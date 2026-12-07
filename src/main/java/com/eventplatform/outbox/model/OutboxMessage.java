package com.eventplatform.outbox.model;

import java.util.UUID;

public record OutboxMessage(
        OutboxAggregateType aggregateType,
        UUID aggregateId,
        String topic,
        String key,
        String payload,
        String correlationId
) {
}
