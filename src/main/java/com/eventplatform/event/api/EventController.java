package com.eventplatform.event.api;

import com.eventplatform.common.model.PageResponse;
import com.eventplatform.event.constants.EventConstants;
import com.eventplatform.event.model.BatchPublishResponse;
import com.eventplatform.event.model.EventResponse;
import com.eventplatform.event.model.EventSearchCriteria;
import com.eventplatform.event.model.EventStatus;
import com.eventplatform.event.model.EventStatusResponse;
import com.eventplatform.event.model.PublishEventBatchRequest;
import com.eventplatform.event.model.PublishEventRequest;
import com.eventplatform.event.model.PublishedEventResponse;
import com.eventplatform.event.service.EventIngestionService;
import com.eventplatform.event.service.EventQueryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(EventConstants.BASE_PATH)
public class EventController {

    private final EventIngestionService ingestionService;
    private final EventQueryService queryService;

    public EventController(EventIngestionService ingestionService, EventQueryService queryService) {
        this.ingestionService = ingestionService;
        this.queryService = queryService;
    }

    @PostMapping
    public ResponseEntity<PublishedEventResponse> publish(@Valid @RequestBody PublishEventRequest request) {
        PublishedEventResponse response = ingestionService.publish(request);
        HttpStatus status = response.duplicate() ? HttpStatus.OK : HttpStatus.ACCEPTED;
        return ResponseEntity.status(status)
                .location(URI.create(EventConstants.BASE_PATH + "/" + response.id()))
                .body(response);
    }

    @PostMapping("/batch")
    public ResponseEntity<BatchPublishResponse> publishBatch(@Valid @RequestBody PublishEventBatchRequest request) {
        return ResponseEntity.accepted().body(ingestionService.publishBatch(request.events()));
    }

    @GetMapping("/{id}")
    public EventResponse getEvent(@PathVariable UUID id) {
        return queryService.getEvent(id);
    }

    @GetMapping("/{id}/status")
    public EventStatusResponse getStatus(@PathVariable UUID id) {
        return queryService.getStatus(id);
    }

    @GetMapping
    public PageResponse<EventResponse> search(
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) String source,
            @RequestParam(required = false) EventStatus status,
            @RequestParam(required = false) String correlationId,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "" + EventConstants.DEFAULT_PAGE_SIZE)
            @Min(1) @Max(EventConstants.MAX_PAGE_SIZE) int size) {
        EventSearchCriteria criteria = new EventSearchCriteria(eventType, source, status, correlationId, from, to);
        return queryService.search(criteria, page, size);
    }
}
