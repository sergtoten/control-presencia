package software.ulpgc.presencia.application.model;

import java.time.Instant;
import java.util.UUID;

public record Punch(
        String punchId, String organizationId,
        String personId, String recordedBy, ClockType type, Instant occurredAt, ClockOrigin origin
) {

    public static Punch create(String organizationId, String personId, String recordedBy, ClockType type, Instant now, ClockOrigin origin) {
        return new Punch(UUID.randomUUID().toString(), organizationId, personId, recordedBy, type, now, origin);
    }

}
