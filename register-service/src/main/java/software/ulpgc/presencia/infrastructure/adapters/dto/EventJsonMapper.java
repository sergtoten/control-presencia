package software.ulpgc.presencia.infrastructure.adapters.dto;

import software.ulpgc.presencia.application.model.event.RegisterEvent;

public final class EventJsonMapper {

    private static final String SOURCE = "register-service";

    private EventJsonMapper() {
    }

    public static EventJson from(RegisterEvent event) {
        return new EventJson(
                event.eventId(),
                event.occurredAt().toString(),
                SOURCE,
                event.getClass().getSimpleName(),
                event.personId());
    }
}
