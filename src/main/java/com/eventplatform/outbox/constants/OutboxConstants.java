package com.eventplatform.outbox.constants;

public final class OutboxConstants {

    public static final int MAX_ERROR_LENGTH = 1000;
    public static final int MAX_DRAIN_ROUNDS_PER_TICK = 10;

    public static final String METRIC_PUBLISHED = "outbox.published";
    public static final String METRIC_PUBLISH_FAILURES = "outbox.publish.failures";
    public static final String METRIC_PENDING = "outbox.pending";
    public static final String METRIC_OLDEST_PENDING_AGE = "outbox.oldest.pending.age";
    public static final String BASE_UNIT_SECONDS = "seconds";

    private OutboxConstants() {
    }
}
