package com.eventplatform.outbox.service;

import com.eventplatform.common.constants.MessagingConstants;
import com.eventplatform.outbox.constants.OutboxConstants;
import com.eventplatform.outbox.model.OutboxAggregateType;
import com.eventplatform.outbox.model.OutboxEvent;
import com.eventplatform.outbox.model.OutboxMessagesPublished;
import com.eventplatform.outbox.repository.OutboxEventRepository;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OutboxRelayService {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelayService.class);

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final OutboxMetrics outboxMetrics;
    private final int batchSize;
    private final long sendTimeoutMs;

    public OutboxRelayService(OutboxEventRepository outboxEventRepository,
                              KafkaTemplate<String, String> kafkaTemplate,
                              ApplicationEventPublisher applicationEventPublisher,
                              OutboxMetrics outboxMetrics,
                              @Value("${eventplatform.outbox.batch-size}") int batchSize,
                              @Value("${eventplatform.outbox.send-timeout-ms}") long sendTimeoutMs) {
        this.outboxEventRepository = outboxEventRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.applicationEventPublisher = applicationEventPublisher;
        this.outboxMetrics = outboxMetrics;
        this.batchSize = batchSize;
        this.sendTimeoutMs = sendTimeoutMs;
    }

    public int getBatchSize() {
        return batchSize;
    }

    @Transactional
    public int publishNextBatch() {
        List<OutboxEvent> batch = outboxEventRepository.lockNextUnpublished(batchSize);
        if (batch.isEmpty()) {
            return 0;
        }

        List<OutboxEvent> sent = new ArrayList<>();
        List<CompletableFuture<SendResult<String, String>>> futures = new ArrayList<>();
        for (OutboxEvent outboxEvent : batch) {
            CompletableFuture<SendResult<String, String>> future = send(outboxEvent);
            sent.add(outboxEvent);
            futures.add(future);
            if (isBrokerUnavailable(future)) {
                break;
            }
        }

        Instant publishedAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(sendTimeoutMs);
        List<OutboxEvent> published = new ArrayList<>();
        for (int i = 0; i < sent.size(); i++) {
            OutboxEvent outboxEvent = sent.get(i);
            String error = awaitAck(futures.get(i), deadline);
            if (Objects.isNull(error)) {
                outboxEvent.markPublished(publishedAt);
                published.add(outboxEvent);
            } else {
                outboxEvent.recordFailure(error);
                outboxMetrics.recordFailure();
                log.atWarn()
                        .addKeyValue("outboxId", outboxEvent.getId())
                        .addKeyValue("topic", outboxEvent.getTopic())
                        .addKeyValue("attempts", outboxEvent.getAttempts())
                        .log("Outbox message not acknowledged by Kafka: {}", error);
            }
        }

        notifyPublished(published);
        outboxMetrics.recordPublished(published.size());
        if (!published.isEmpty()) {
            log.atDebug().addKeyValue("count", published.size()).log("Outbox batch published");
        }
        return published.size();
    }

    private CompletableFuture<SendResult<String, String>> send(OutboxEvent outboxEvent) {
        try {
            return kafkaTemplate.send(toRecord(outboxEvent));
        } catch (KafkaException ex) {
            return CompletableFuture.failedFuture(ex);
        }
    }

    private boolean isBrokerUnavailable(CompletableFuture<SendResult<String, String>> future) {
        return future.isCompletedExceptionally()
                && NestedExceptionUtils.getMostSpecificCause(future.exceptionNow())
                        instanceof org.apache.kafka.common.errors.TimeoutException;
    }

    private ProducerRecord<String, String> toRecord(OutboxEvent outboxEvent) {
        ProducerRecord<String, String> record =
                new ProducerRecord<>(outboxEvent.getTopic(), outboxEvent.getMessageKey(), outboxEvent.getPayload());
        if (Objects.nonNull(outboxEvent.getCorrelationId())) {
            record.headers().add(MessagingConstants.HEADER_CORRELATION_ID,
                    outboxEvent.getCorrelationId().getBytes(StandardCharsets.UTF_8));
        }
        return record;
    }

    private String awaitAck(CompletableFuture<SendResult<String, String>> future, long deadlineNanos) {
        try {
            future.get(Math.max(0, deadlineNanos - System.nanoTime()), TimeUnit.NANOSECONDS);
            return null;
        } catch (ExecutionException ex) {
            return truncate(NestedExceptionUtils.getMostSpecificCause(ex).toString());
        } catch (TimeoutException ex) {
            return truncate("Timed out waiting for Kafka acknowledgement");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return truncate("Interrupted while waiting for Kafka acknowledgement");
        }
    }

    private void notifyPublished(List<OutboxEvent> published) {
        Map<OutboxAggregateType, List<UUID>> idsByType = published.stream()
                .collect(Collectors.groupingBy(OutboxEvent::getAggregateType,
                        Collectors.mapping(OutboxEvent::getAggregateId, Collectors.toList())));
        idsByType.forEach((type, ids) ->
                applicationEventPublisher.publishEvent(new OutboxMessagesPublished(type, ids)));
    }

    private String truncate(String error) {
        return error.length() <= OutboxConstants.MAX_ERROR_LENGTH
                ? error
                : error.substring(0, OutboxConstants.MAX_ERROR_LENGTH);
    }
}
