package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.Incident;

public record IncidentView(String incidentId, String personId, String date, String type, String description,
                           String registeredBy, String registeredAt) {

    public static IncidentView of(Incident incident) {
        return new IncidentView(incident.id(), incident.personId(), incident.date().toString(),
                incident.type().name(), incident.description(), incident.registeredBy(),
                incident.registeredAt().toString());
    }
}
