package com.eventplatform.event.model;

import com.eventplatform.event.constants.EventConstants;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record PublishEventBatchRequest(
        @NotEmpty
        @Size(max = EventConstants.MAX_BATCH_SIZE)
        List<@Valid @NotNull PublishEventRequest> events
) {
}
