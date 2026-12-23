package software.ulpgc.presencia.application.model.event;

import software.ulpgc.presencia.application.model.IncidentType;

import java.time.Instant;
import java.time.LocalDate;

public record IncidentRegistered(String eventId, Instant occurredAt, String personId,
                                 String organizationId, String incidentId,
                                 String affectedPersonId, LocalDate date,
                                 IncidentType type) {
}