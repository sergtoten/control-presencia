package software.ulpgc.presencia.application.model.event;

import java.time.Instant;

public record ClockCodeGenerated(
        String eventId, Instant occurredAt, String personId, String organizationId,
        Instant expiresAt
) implements ClockEvent {
}
