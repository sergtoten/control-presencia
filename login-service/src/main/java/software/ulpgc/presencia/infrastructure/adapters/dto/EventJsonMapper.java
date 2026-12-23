package software.ulpgc.presencia.infrastructure.adapters.dto;

import software.ulpgc.presencia.application.model.event.LoginEvent;

public final class EventJsonMapper {

    private static final String SOURCE = "login-service";

    private EventJsonMapper() {
    }

    public static EventJson from(LoginEvent event) {
        return new EventJson(
                event.eventId(),
                event.occurredAt().toString(),
                SOURCE,
                event.getClass().getSimpleName(),
                event.personId());
    }
}
