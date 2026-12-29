package software.ulpgc.presencia.infrastructure.adapters.dto;

import software.ulpgc.presencia.application.model.event.MemberAdded;
import software.ulpgc.presencia.application.model.event.MemberRemoved;
import software.ulpgc.presencia.application.model.event.MemberRoleChanged;
import software.ulpgc.presencia.application.model.event.OrganizationCreated;
import software.ulpgc.presencia.application.model.event.OrganizationEvent;

import java.util.Map;

public final class EventJsonMapper {

    private static final String SOURCE = "organization-service";

    private EventJsonMapper() {
    }

    public static EventJson from(OrganizationEvent event) {
        return switch (event) {
            case OrganizationCreated e -> json(e, "OrganizationCreated", Map.of());
            case MemberAdded e -> json(e, "MemberAdded", added(e));
            case MemberRoleChanged e -> json(e, "MemberRoleChanged",  roleChanged(e));
            case MemberRemoved e -> json(e, "MemberRemoved", Map.of("memberId", e.memberId()));
        };
    }

    private static EventJson json(OrganizationEvent event, String type, Map<String,String> data) {
        String at = event.occurredAt().toString();
        return new EventJson(event.eventId(), at, SOURCE, type,
                event.personId(), event.organizationId(), data);
    }

    private static Map<String,String> added(MemberAdded event) {
        return  Map.of("memberId", event.memberId(),"role", event.role().name());
    }

    private static Map<String,String> roleChanged(MemberRoleChanged event) {
        return  Map.of("memberId", event.memberId(),"oldRole",
                event.oldRole().name(), "newRole", event.newRole().name());
    }

}
