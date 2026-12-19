package com.theugry.worldalerts.api;

import java.util.UUID;
import javax.annotation.Nullable;

/**
 * Immutable result of attempting to publish a world alert event.
 */
public record WorldAlertPublishResult(
        Status status,
        @Nullable UUID eventId,
        int hudRecipients,
        int chatRecipients,
        String detail
) {
    public enum Status {
        PUBLISHED,
        DUPLICATE_EVENT,
        UNKNOWN_EVENT_TYPE,
        RATE_LIMITED,
        INVALID_INPUT,
        SERVER_NOT_READY,
        NO_RECIPIENTS
    }

    public boolean isPublished() {
        return status == Status.PUBLISHED;
    }

    public static WorldAlertPublishResult rejected(Status status, @Nullable UUID eventId, String detail) {
        return new WorldAlertPublishResult(status, eventId, 0, 0, detail);
    }
}
