package com.eventplatform.outbox.model;

import java.util.List;
import java.util.UUID;

public record OutboxMessagesPublished(
        OutboxAggregateType aggregateType,
        List<UUID> aggregateIds
) {
}
