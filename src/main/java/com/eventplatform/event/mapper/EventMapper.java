package com.eventplatform.event.mapper;

import com.eventplatform.event.model.Event;
import com.eventplatform.event.model.EventResponse;
import com.eventplatform.event.model.EventStatusResponse;
import com.eventplatform.event.model.PublishEventRequest;
import com.eventplatform.event.model.PublishedEventResponse;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public Event toEntity(PublishEventRequest request, String payloadJson, String correlationId, Instant receivedAt) {
        return new Event(
                request.eventId(),
                request.eventType(),
                request.source(),
                payloadJson,
                correlationId,
                request.timestamp(),
                receivedAt);
    }

    public PublishedEventResponse toPublishedResponse(Event event) {
        return new PublishedEventResponse(event.getId(), event.getEventId(), event.getStatus(), event.getReceivedAt());
    }

    public EventResponse toResponse(Event event) {
        return new EventResponse(
                event.getId(),
                event.getEventId(),
                event.getEventType(),
                event.getSource(),
                event.getPayload(),
                event.getOccurredAt(),
                event.getCorrelationId(),
                event.getStatus(),
                event.getReceivedAt(),
                event.getUpdatedAt());
    }

    public EventStatusResponse toStatusResponse(Event event) {
        return new EventStatusResponse(
                event.getId(), event.getEventId(), event.getStatus(), event.getReceivedAt(), event.getUpdatedAt());
    }
}
