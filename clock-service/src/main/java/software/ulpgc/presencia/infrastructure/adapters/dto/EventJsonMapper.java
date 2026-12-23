package software.ulpgc.presencia.infrastructure.adapters.dto;

import software.ulpgc.presencia.application.model.event.ClockCodeGenerated;
import software.ulpgc.presencia.application.model.event.ClockEvent;
import software.ulpgc.presencia.application.model.event.ClockRecorded;
import software.ulpgc.presencia.application.model.event.ClockRejected;

import java.util.Map;

public final class EventJsonMapper {

    private static final String SOURCE = "clock-service";

    private EventJsonMapper() {
    }

    public static EventJson from(ClockEvent event) {
        return switch (event) {
            case ClockRecorded e -> json(e, "ClockRecorded", Map.of(
                    "punchId", e.punchId(),
                    "type", e.type().name(),
                    "origin", e.origin().name()));
            case ClockRejected e -> json(e, "ClockRejected", Map.of(
                    "type", e.type().name(),
                    "reason", e.reason()));
            case ClockCodeGenerated e -> json(e, "ClockCodeGenerated", Map.of(
                    "expiresAt", e.expiresAt().toString()));
        };
    }

    private static EventJson json(ClockEvent event, String type, Map<String, String> data) {
        return new EventJson(event.eventId(), event.occurredAt().toString(), SOURCE, type,
                event.personId(), event.organizationId(), data);
    }
}
