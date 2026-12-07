package com.eventplatform.common.model;

public record FieldViolation(
        String field,
        String message
) {
}
