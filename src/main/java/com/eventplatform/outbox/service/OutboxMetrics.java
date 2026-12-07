package com.eventplatform.outbox.service;

import com.eventplatform.outbox.constants.OutboxConstants;
import com.eventplatform.outbox.repository.OutboxEventRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class OutboxMetrics {

    private final Counter published;
    private final Counter publishFailures;

    public OutboxMetrics(MeterRegistry registry, OutboxEventRepository repository) {
        this.published = Counter.builder(OutboxConstants.METRIC_PUBLISHED)
                .description("Outbox messages acknowledged by Kafka")
                .register(registry);
        this.publishFailures = Counter.builder(OutboxConstants.METRIC_PUBLISH_FAILURES)
                .description("Outbox messages Kafka did not acknowledge; retried on the next poll")
                .register(registry);
        Gauge.builder(OutboxConstants.METRIC_PENDING, repository, OutboxEventRepository::countByPublishedAtIsNull)
                .description("Outbox messages waiting to be published")
                .register(registry);
        Gauge.builder(OutboxConstants.METRIC_OLDEST_PENDING_AGE, repository, OutboxMetrics::oldestPendingAgeSeconds)
                .description("Age of the oldest unpublished outbox message")
                .baseUnit(OutboxConstants.BASE_UNIT_SECONDS)
                .register(registry);
    }

    public void recordPublished(int count) {
        published.increment(count);
    }

    public void recordFailure() {
        publishFailures.increment();
    }

    private static double oldestPendingAgeSeconds(OutboxEventRepository repository) {
        return repository.findOldestUnpublishedCreatedAt()
                .map(createdAt -> Duration.between(createdAt, Instant.now()).toMillis() / 1000.0)
                .orElse(0.0);
    }
}
