package software.ulpgc.presencia.application.model.event;

import java.time.Instant;
import java.util.Optional;

public record ClockPunched(String eventId, Instant occurredAt, Optional<String> organizationId,
                           String personId, boolean entry, boolean qr) implements LakeEvent {

    @Override
    public String type() {
        return "ClockRecorded";
    }
}
