package com.eventplatform.event.constants;

public final class EventConstants {

    public static final String BASE_PATH = "/api/v1/events";

    public static final int MAX_BATCH_SIZE = 100;
    public static final int MAX_PAYLOAD_BYTES = 256 * 1024;
    public static final int MAX_PAGE_SIZE = 100;
    public static final int DEFAULT_PAGE_SIZE = 20;

    public static final int MAX_EVENT_ID_LENGTH = 100;
    public static final int MAX_EVENT_TYPE_LENGTH = 100;
    public static final int MAX_SOURCE_LENGTH = 100;
    public static final int MAX_CORRELATION_ID_LENGTH = 128;

    public static final String EVENT_ID_PATTERN = "^[A-Za-z0-9._:-]*$";
    public static final String EVENT_TYPE_PATTERN = "^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+$";

    public static final String EVENT_ID_PATTERN_MESSAGE = "may only contain letters, digits, '.', '_', ':' and '-'";
    public static final String EVENT_TYPE_PATTERN_MESSAGE = "must be dot-separated lowercase words, e.g. order.created";
    public static final String PAYLOAD_NOT_OBJECT_MESSAGE = "payload must be a JSON object";

    public static final String FIELD_EVENT_TYPE = "eventType";
    public static final String FIELD_SOURCE = "source";
    public static final String FIELD_STATUS = "status";
    public static final String FIELD_CORRELATION_ID = "correlationId";
    public static final String FIELD_RECEIVED_AT = "receivedAt";

    public static final String TOPIC_EVENTS = "events.v1";

    public static final String METRIC_EVENTS_RECEIVED = "events.received";
    public static final String METRIC_EVENTS_DUPLICATE = "events.duplicate";
    public static final String METRIC_BATCH_SIZE = "events.ingest.batch.size";
    public static final String TAG_INGESTION_MODE = "mode";
    public static final String MODE_SINGLE = "single";
    public static final String MODE_BATCH = "batch";

    private EventConstants() {
    }
}
