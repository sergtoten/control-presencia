package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.Incident;
import software.ulpgc.presencia.application.model.event.IncidentRegistered;

import java.util.UUID;

public final class IncidentEvents {

    private IncidentEvents() {
    }

    public static IncidentRegistered registered(Incident incident) {
        return new IncidentRegistered(UUID.randomUUID().toString(), incident.registeredAt(), incident.registeredBy(),
                incident.organizationId(), incident.id(), incident.personId(), incident.date(), incident.type());
    }
}
