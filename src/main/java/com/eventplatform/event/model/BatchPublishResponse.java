package com.eventplatform.event.model;

import java.util.List;

public record BatchPublishResponse(
        int count,
        List<PublishedEventResponse> events
) {
}
