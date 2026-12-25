package software.ulpgc.presencia.application.model.event;

import java.time.Instant;
import java.util.Optional;

public record OtherActivity(String eventId, Instant occurredAt, Optional<String> organizationId,
                            String type) implements LakeEvent {
}
