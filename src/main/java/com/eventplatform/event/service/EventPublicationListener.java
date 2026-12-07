package com.eventplatform.event.service;

import com.eventplatform.event.model.EventStatus;
import com.eventplatform.event.repository.EventRepository;
import com.eventplatform.outbox.model.OutboxAggregateType;
import com.eventplatform.outbox.model.OutboxMessagesPublished;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class EventPublicationListener {

    private final EventRepository eventRepository;

    public EventPublicationListener(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @EventListener
    public void onPublished(OutboxMessagesPublished published) {
        if (OutboxAggregateType.EVENT.equals(published.aggregateType())) {
            eventRepository.transitionStatus(published.aggregateIds(), EventStatus.RECEIVED, EventStatus.PUBLISHED);
        }
    }
}
