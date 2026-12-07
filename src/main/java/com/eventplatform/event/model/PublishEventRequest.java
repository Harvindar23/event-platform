package com.eventplatform.event.model;

import com.eventplatform.event.constants.EventConstants;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Objects;
import tools.jackson.databind.JsonNode;

public record PublishEventRequest(
        @NotBlank
        @Size(max = EventConstants.MAX_EVENT_ID_LENGTH)
        @Pattern(regexp = EventConstants.EVENT_ID_PATTERN, message = EventConstants.EVENT_ID_PATTERN_MESSAGE)
        String eventId,

        @NotBlank
        @Size(max = EventConstants.MAX_EVENT_TYPE_LENGTH)
        @Pattern(regexp = EventConstants.EVENT_TYPE_PATTERN, message = EventConstants.EVENT_TYPE_PATTERN_MESSAGE)
        String eventType,

        @NotBlank
        @Size(max = EventConstants.MAX_SOURCE_LENGTH)
        String source,

        @NotNull
        JsonNode payload,

        @NotNull
        Instant timestamp,

        @Size(max = EventConstants.MAX_CORRELATION_ID_LENGTH)
        String correlationId
) {

    @JsonIgnore
    @AssertTrue(message = EventConstants.PAYLOAD_NOT_OBJECT_MESSAGE)
    public boolean isPayloadObject() {
        return Objects.isNull(payload) || payload.isObject();
    }
}
