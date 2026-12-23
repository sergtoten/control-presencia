package software.ulpgc.presencia.infrastructure.adapters.dto;

import software.ulpgc.presencia.application.model.event.MemberAdded;
import software.ulpgc.presencia.application.model.event.MemberRemoved;
import software.ulpgc.presencia.application.model.event.MemberRoleChanged;
import software.ulpgc.presencia.application.model.event.OrganizationCreated;
import software.ulpgc.presencia.application.model.event.OrganizationEvent;

public final class EventJsonMapper {

    private static final String SOURCE = "organization-service";

    private EventJsonMapper() {
    }

    public static EventJson from(OrganizationEvent event) {
        String at = event.occurredAt().toString();
        return switch (event) {
            case OrganizationCreated e -> new EventJson(e.eventId(), at, SOURCE, "OrganizationCreated",
                    e.personId(), e.organizationId(), null, null, null, null);
            case MemberAdded e -> new EventJson(e.eventId(), at, SOURCE, "MemberAdded",
                    e.personId(), e.organizationId(), e.memberId(), e.role().name(), null, null);
            case MemberRoleChanged e -> new EventJson(e.eventId(), at, SOURCE, "MemberRoleChanged",
                    e.personId(), e.organizationId(), e.memberId(), null, e.oldRole().name(), e.newRole().name());
            case MemberRemoved e -> new EventJson(e.eventId(), at, SOURCE, "MemberRemoved",
                    e.personId(), e.organizationId(), e.memberId(), null, null, null);
        };
    }
}
