package software.ulpgc.presencia.application.model.event;

import software.ulpgc.presencia.application.model.ClockOrigin;
import software.ulpgc.presencia.application.model.ClockType;

import java.time.Instant;

public record ClockRecorded(
        String eventId, Instant occurredAt, String personId, String organizationId,
        String punchId, String punchedPersonId, ClockType type, ClockOrigin origin
) implements ClockEvent {
}
