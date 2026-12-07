package com.eventplatform.common.constants;

public final class ErrorConstants {

    public static final String PROPERTY_ERRORS = "errors";
    public static final String PROPERTY_CORRELATION_ID = "correlationId";

    public static final String TITLE_VALIDATION_FAILED = "Validation failed";
    public static final String TITLE_NOT_FOUND = "Resource not found";
    public static final String TITLE_CONFLICT = "Conflict";
    public static final String TITLE_PAYLOAD_TOO_LARGE = "Payload too large";
    public static final String TITLE_INTERNAL_ERROR = "Internal server error";

    public static final String DETAIL_VALIDATION_FAILED = "One or more fields are invalid";
    public static final String DETAIL_INTERNAL_ERROR = "An unexpected error occurred";

    private ErrorConstants() {
    }
}
