package software.ulpgc.presencia.infrastructure.adapters.dto;

import software.ulpgc.presencia.application.model.event.EmployeeSaved;

public final class EventJsonMapper {

    private static final String SOURCE = "employee-service";

    private EventJsonMapper() {
    }

    public static EventJson from(EmployeeSaved event) {
        return new EventJson(event.eventId(), event.occurredAt().toString(), SOURCE, "EmployeeSaved",
                event.personId(), event.organizationId(), event.affectedPersonId());
    }
}
