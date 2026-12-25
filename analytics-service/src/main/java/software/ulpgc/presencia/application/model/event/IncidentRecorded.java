package software.ulpgc.presencia.application.model.event;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

/** personId is who the incident is about, not who wrote it down. */
public record IncidentRecorded(String eventId, Instant occurredAt, Optional<String> organizationId,
                               String personId, String incidentType, LocalDate date) implements LakeEvent {

    @Override
    public String type() {
        return "IncidentRegistered";
    }
}
