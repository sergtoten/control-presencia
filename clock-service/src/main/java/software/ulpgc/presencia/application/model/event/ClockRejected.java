package software.ulpgc.presencia.application.model.event;

import software.ulpgc.presencia.application.model.ClockType;

import java.time.Instant;

public record ClockRejected(
        String eventId, Instant occurredAt, String personId, String organizationId,
        ClockType type, String reason
) implements ClockEvent {
}
