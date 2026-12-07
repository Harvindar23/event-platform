package com.eventplatform.event.service;

import com.eventplatform.event.constants.EventConstants;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class EventMetrics {

    private final Counter receivedSingle;
    private final Counter receivedBatch;
    private final DistributionSummary batchSize;

    public EventMetrics(MeterRegistry registry) {
        this.receivedSingle = Counter.builder(EventConstants.METRIC_EVENTS_RECEIVED)
                .description("Events accepted and persisted")
                .tag(EventConstants.TAG_INGESTION_MODE, EventConstants.MODE_SINGLE)
                .register(registry);
        this.receivedBatch = Counter.builder(EventConstants.METRIC_EVENTS_RECEIVED)
                .description("Events accepted and persisted")
                .tag(EventConstants.TAG_INGESTION_MODE, EventConstants.MODE_BATCH)
                .register(registry);
        this.batchSize = DistributionSummary.builder(EventConstants.METRIC_BATCH_SIZE)
                .description("Number of events per accepted batch request")
                .register(registry);
    }

    public void recordSingle() {
        receivedSingle.increment();
    }

    public void recordBatch(int size) {
        receivedBatch.increment(size);
        batchSize.record(size);
    }
}
