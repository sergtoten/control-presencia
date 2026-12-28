package software.ulpgc.presencia.application.model.event;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

public record IncidentRecorded(String eventId, Instant occurredAt, Optional<String> organizationId,
                               String personId, String incidentType, LocalDate date) implements LakeEvent {

    @Override
    public String type() {
        return "IncidentRegistered";
    }
}
