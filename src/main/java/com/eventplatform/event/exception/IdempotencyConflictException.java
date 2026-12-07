package com.eventplatform.event.exception;

import com.eventplatform.common.error.ConflictException;

public class IdempotencyConflictException extends ConflictException {

    public IdempotencyConflictException(String source, String eventId) {
        super("Event " + eventId + " from source " + source
                + " was already received with a different eventType, timestamp or payload");
    }
}
