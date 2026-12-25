package software.ulpgc.presencia.infrastructure.adapters.dto;

import software.ulpgc.presencia.application.model.event.IncidentRegistered;

import java.util.Map;

public final class EventJsonMapper {

    private static final String SOURCE = "presence-service";

    private EventJsonMapper() {
    }

    public static EventJson from(IncidentRegistered event) {
        return new EventJson(event.eventId(), event.occurredAt().toString(), SOURCE,
                "IncidentRegistered", event.personId(), event.organizationId(),
                data(event));
    }

    private static Map<String, String> data(IncidentRegistered event) {
        return Map.of("incidentId", event.incidentId(),
                "affectedPersonId", event.affectedPersonId(),
                "date", event.date().toString(),
                "type", event.type().name());
    }
}
