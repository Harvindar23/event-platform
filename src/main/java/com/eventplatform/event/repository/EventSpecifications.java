package com.eventplatform.event.repository;

import com.eventplatform.event.constants.EventConstants;
import com.eventplatform.event.model.Event;
import com.eventplatform.event.model.EventSearchCriteria;
import java.util.Objects;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class EventSpecifications {

    private EventSpecifications() {
    }

    public static Specification<Event> matching(EventSearchCriteria criteria) {
        Specification<Event> spec = Specification.unrestricted();
        if (StringUtils.hasText(criteria.eventType())) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get(EventConstants.FIELD_EVENT_TYPE), criteria.eventType()));
        }
        if (StringUtils.hasText(criteria.source())) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get(EventConstants.FIELD_SOURCE), criteria.source()));
        }
        if (Objects.nonNull(criteria.status())) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get(EventConstants.FIELD_STATUS), criteria.status()));
        }
        if (StringUtils.hasText(criteria.correlationId())) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get(EventConstants.FIELD_CORRELATION_ID), criteria.correlationId()));
        }
        if (Objects.nonNull(criteria.from())) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get(EventConstants.FIELD_RECEIVED_AT), criteria.from()));
        }
        if (Objects.nonNull(criteria.to())) {
            spec = spec.and((root, query, cb) -> cb.lessThan(root.get(EventConstants.FIELD_RECEIVED_AT), criteria.to()));
        }
        return spec;
    }
}
