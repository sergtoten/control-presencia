package software.ulpgc.presencia.application.model.event;

import java.time.Instant;
import java.util.Optional;

public record ClockRefused(String eventId, Instant occurredAt, Optional<String> organizationId,
                           String personId) implements LakeEvent {

    @Override
    public String type() {
        return "ClockRejected";
    }
}
