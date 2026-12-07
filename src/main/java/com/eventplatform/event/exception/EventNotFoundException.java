package com.eventplatform.event.exception;

import com.eventplatform.common.error.ResourceNotFoundException;
import java.util.UUID;

public class EventNotFoundException extends ResourceNotFoundException {

    public EventNotFoundException(UUID id) {
        super("Event not found: " + id);
    }
}
