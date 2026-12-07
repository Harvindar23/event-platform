package com.eventplatform.event.service;

import com.eventplatform.common.constants.LoggingConstants;
import com.eventplatform.common.error.PayloadTooLargeException;
import com.eventplatform.event.constants.EventConstants;
import com.eventplatform.event.mapper.EventMapper;
import com.eventplatform.event.model.BatchPublishResponse;
import com.eventplatform.event.model.Event;
import com.eventplatform.event.model.PublishEventRequest;
import com.eventplatform.event.model.PublishedEventResponse;
import com.eventplatform.event.repository.EventRepository;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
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
    private final EventMapper eventMapper;
    private final EventMetrics eventMetrics;
    private final JsonMapper jsonMapper;

    public EventIngestionService(EventRepository eventRepository, EventMapper eventMapper,
                                 EventMetrics eventMetrics, JsonMapper jsonMapper) {
        this.eventRepository = eventRepository;
        this.eventMapper = eventMapper;
        this.eventMetrics = eventMetrics;
        this.jsonMapper = jsonMapper;
    }

    @Transactional
    public PublishedEventResponse publish(PublishEventRequest request) {
        Event saved = eventRepository.save(toEntity(request, now()));
        eventMetrics.recordSingle();
        log.atInfo()
                .addKeyValue("eventId", saved.getEventId())
                .addKeyValue("eventType", saved.getEventType())
                .addKeyValue("source", saved.getSource())
                .log("Event received");
        return eventMapper.toPublishedResponse(saved);
    }

    @Transactional
    public BatchPublishResponse publishBatch(List<PublishEventRequest> requests) {
        Instant receivedAt = now();
        List<Event> entities = requests.stream().map(request -> toEntity(request, receivedAt)).toList();
        List<PublishedEventResponse> saved = eventRepository.saveAll(entities).stream()
                .map(eventMapper::toPublishedResponse)
                .toList();
        eventMetrics.recordBatch(saved.size());
        log.atInfo().addKeyValue("count", saved.size()).log("Event batch received");
        return new BatchPublishResponse(saved.size(), saved);
    }

    private Event toEntity(PublishEventRequest request, Instant receivedAt) {
        String payloadJson = jsonMapper.writeValueAsString(request.payload());
        int payloadBytes = payloadJson.getBytes(StandardCharsets.UTF_8).length;
        if (payloadBytes > EventConstants.MAX_PAYLOAD_BYTES) {
            throw new PayloadTooLargeException(request.eventId(), payloadBytes, EventConstants.MAX_PAYLOAD_BYTES);
        }
        return eventMapper.toEntity(request, payloadJson, resolveCorrelationId(request), receivedAt);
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
