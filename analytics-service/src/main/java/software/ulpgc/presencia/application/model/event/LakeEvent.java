package software.ulpgc.presencia.application.model.event;

import java.time.Instant;
import java.util.Optional;

/** An event read from the data lake, whatever service wrote it. */
public sealed interface LakeEvent permits ClockPunched, ClockRefused, IncidentRecorded, OtherActivity {

    String eventId();

    Instant occurredAt();

    /** The name the producer gave it, such as ClockRecorded or ScheduleDefined. */
    String type();

    /** Empty for events that do not belong to an organization, such as a registration. */
    Optional<String> organizationId();
}
