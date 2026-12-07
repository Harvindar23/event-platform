package com.eventplatform.event.mapper;

import com.eventplatform.event.model.Event;
import com.eventplatform.event.model.EventMessage;
import com.eventplatform.event.model.EventResponse;
import com.eventplatform.event.model.EventStatusResponse;
import com.eventplatform.event.model.PublishEventRequest;
import com.eventplatform.event.model.PublishedEventResponse;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public Event toEntity(UUID id, PublishEventRequest request, String payloadJson, String correlationId,
                          Instant occurredAt, Instant receivedAt) {
        return new Event(
                id,
                request.eventId(),
                request.eventType(),
                request.source(),
                payloadJson,
                correlationId,
                occurredAt,
                receivedAt);
    }

    public EventMessage toMessage(Event event) {
        return new EventMessage(
                event.getId(),
                event.getEventId(),
                event.getEventType(),
                event.getSource(),
                event.getPayload(),
                event.getOccurredAt(),
                event.getCorrelationId(),
                event.getReceivedAt());
    }

    public PublishedEventResponse toPublishedResponse(Event event, boolean duplicate) {
        return new PublishedEventResponse(
                event.getId(), event.getEventId(), event.getStatus(), event.getReceivedAt(), duplicate);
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
