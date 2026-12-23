package software.ulpgc.presencia.application.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record Incident(
        String id,
        String personId,
        String organizationId,
        LocalDate date,
        IncidentType type,
        String description,
        String registeredBy,
        Instant registeredAt
) {

    public static Incident create(String personId, String organizationId, LocalDate date, IncidentType type,
                                  String description, String registeredBy, Instant registeredAt) {
        return new Incident(UUID.randomUUID().toString(), personId, organizationId, date, type,
                description, registeredBy, registeredAt);
    }

}
