package com.eventplatform.common.error;

public class PayloadTooLargeException extends RuntimeException {

    public PayloadTooLargeException(String eventId, int actualBytes, int maxBytes) {
        super("Payload of event " + eventId + " is " + actualBytes + " bytes; the limit is " + maxBytes + " bytes");
    }
}
