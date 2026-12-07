package com.eventplatform.outbox.service;

import com.eventplatform.outbox.constants.OutboxConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OutboxRelayScheduler {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelayScheduler.class);

    private final OutboxRelayService relayService;

    public OutboxRelayScheduler(OutboxRelayService relayService) {
        this.relayService = relayService;
    }

    @Scheduled(fixedDelayString = "${eventplatform.outbox.poll-interval-ms}")
    public void relay() {
        try {
            int rounds = 0;
            int published;
            do {
                published = relayService.publishNextBatch();
                rounds++;
            } while (published == relayService.getBatchSize() && rounds < OutboxConstants.MAX_DRAIN_ROUNDS_PER_TICK);
        } catch (RuntimeException ex) {
            log.error("Outbox relay run failed", ex);
        }
    }
}
