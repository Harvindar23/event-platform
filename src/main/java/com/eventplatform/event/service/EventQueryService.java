package com.eventplatform.event.service;

import com.eventplatform.common.model.PageResponse;
import com.eventplatform.event.constants.EventConstants;
import com.eventplatform.event.exception.EventNotFoundException;
import com.eventplatform.event.mapper.EventMapper;
import com.eventplatform.event.model.Event;
import com.eventplatform.event.model.EventResponse;
import com.eventplatform.event.model.EventSearchCriteria;
import com.eventplatform.event.model.EventStatusResponse;
import com.eventplatform.event.repository.EventRepository;
import com.eventplatform.event.repository.EventSpecifications;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EventQueryService {

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;

    public EventQueryService(EventRepository eventRepository, EventMapper eventMapper) {
        this.eventRepository = eventRepository;
        this.eventMapper = eventMapper;
    }

    public EventResponse getEvent(UUID id) {
        return eventMapper.toResponse(findEvent(id));
    }

    public EventStatusResponse getStatus(UUID id) {
        return eventMapper.toStatusResponse(findEvent(id));
    }

    public PageResponse<EventResponse> search(EventSearchCriteria criteria, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, EventConstants.FIELD_RECEIVED_AT));
        return PageResponse.from(
                eventRepository.findAll(EventSpecifications.matching(criteria), pageRequest),
                eventMapper::toResponse);
    }

    private Event findEvent(UUID id) {
        return eventRepository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
    }
}
