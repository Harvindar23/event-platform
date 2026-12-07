package com.eventplatform.event.service;

import com.eventplatform.common.constants.LoggingConstants;
import com.eventplatform.common.error.PayloadTooLargeException;
import com.eventplatform.common.util.UuidV7;
import com.eventplatform.event.constants.EventConstants;
import com.eventplatform.event.exception.IdempotencyConflictException;
import com.eventplatform.event.mapper.EventMapper;
import com.eventplatform.event.model.BatchPublishResponse;
import com.eventplatform.event.model.Event;
import com.eventplatform.event.model.PublishEventRequest;
import com.eventplatform.event.model.PublishedEventResponse;
import com.eventplatform.event.repository.EventRepository;
import com.eventplatform.event.repository.EventWriteRepository;
import com.eventplatform.outbox.model.OutboxAggregateType;
import com.eventplatform.outbox.model.OutboxMessage;
import com.eventplatform.outbox.service.OutboxService;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import tools.jackson.databind.json.JsonMapper;

@Service
public class EventIngestionService {

    private static final Logger log = LoggerFactory.getLogger(EventIngestionService.class);

    private final EventRepository eventRepository;
    private final EventWriteRepository eventWriteRepository;
    private final OutboxService outboxService;
    private final EventMapper eventMapper;
    private final EventMetrics eventMetrics;
    private final JsonMapper jsonMapper;

    public EventIngestionService(EventRepository eventRepository, EventWriteRepository eventWriteRepository,
                                 OutboxService outboxService, EventMapper eventMapper,
                                 EventMetrics eventMetrics, JsonMapper jsonMapper) {
        this.eventRepository = eventRepository;
        this.eventWriteRepository = eventWriteRepository;
        this.outboxService = outboxService;
        this.eventMapper = eventMapper;
        this.eventMetrics = eventMetrics;
        this.jsonMapper = jsonMapper;
    }

    @Transactional
    public PublishedEventResponse publish(PublishEventRequest request) {
        PublishedEventResponse response = ingest(request, now());
        if (!response.duplicate()) {
            eventMetrics.recordSingle();
        }
        return response;
    }

    @Transactional
    public BatchPublishResponse publishBatch(List<PublishEventRequest> requests) {
        Instant receivedAt = now();
        List<PublishedEventResponse> responses = requests.stream()
                .map(request -> ingest(request, receivedAt))
                .toList();
        int accepted = (int) responses.stream().filter(response -> !response.duplicate()).count();
        eventMetrics.recordBatch(accepted);
        log.atInfo()
                .addKeyValue("count", responses.size())
                .addKeyValue("accepted", accepted)
                .log("Event batch received");
        return new BatchPublishResponse(responses.size(), responses);
    }

    private PublishedEventResponse ingest(PublishEventRequest request, Instant receivedAt) {
        Event candidate = toEntity(request, receivedAt);
        if (eventWriteRepository.insertIfAbsent(candidate).isPresent()) {
            outboxService.enqueue(toOutboxMessage(candidate));
            log.atInfo()
                    .addKeyValue("eventId", candidate.getEventId())
                    .addKeyValue("eventType", candidate.getEventType())
                    .addKeyValue("source", candidate.getSource())
                    .log("Event received");
            return eventMapper.toPublishedResponse(candidate, false);
        }

        Event existing = eventRepository.findBySourceAndEventId(candidate.getSource(), candidate.getEventId())
                .orElseThrow(() -> new IllegalStateException("Conflicting event vanished: " + candidate.getEventId()));
        if (!isSameEvent(existing, candidate)) {
            throw new IdempotencyConflictException(candidate.getSource(), candidate.getEventId());
        }
        eventMetrics.recordDuplicate();
        log.atInfo()
                .addKeyValue("eventId", existing.getEventId())
                .addKeyValue("source", existing.getSource())
                .log("Duplicate event ignored");
        return eventMapper.toPublishedResponse(existing, true);
    }

    private boolean isSameEvent(Event existing, Event candidate) {
        return Objects.equals(existing.getEventType(), candidate.getEventType())
                && Objects.equals(existing.getOccurredAt(), candidate.getOccurredAt())
                && Objects.equals(jsonMapper.readTree(existing.getPayload()), jsonMapper.readTree(candidate.getPayload()));
    }

    private Event toEntity(PublishEventRequest request, Instant receivedAt) {
        String payloadJson = jsonMapper.writeValueAsString(request.payload());
        int payloadBytes = payloadJson.getBytes(StandardCharsets.UTF_8).length;
        if (payloadBytes > EventConstants.MAX_PAYLOAD_BYTES) {
            throw new PayloadTooLargeException(request.eventId(), payloadBytes, EventConstants.MAX_PAYLOAD_BYTES);
        }
        return eventMapper.toEntity(UuidV7.generate(), request, payloadJson, resolveCorrelationId(request),
                request.timestamp().truncatedTo(ChronoUnit.MICROS), receivedAt);
    }

    private OutboxMessage toOutboxMessage(Event event) {
        return new OutboxMessage(
                OutboxAggregateType.EVENT,
                event.getId(),
                EventConstants.TOPIC_EVENTS,
                event.getSource(),
                jsonMapper.writeValueAsString(eventMapper.toMessage(event)),
                event.getCorrelationId());
    }

    private String resolveCorrelationId(PublishEventRequest request) {
        if (StringUtils.hasText(request.correlationId())) {
            return request.correlationId();
        }
        return MDC.get(LoggingConstants.MDC_CORRELATION_ID);
    }

    private Instant now() {
        return Instant.now().truncatedTo(ChronoUnit.MICROS);
    }
}
