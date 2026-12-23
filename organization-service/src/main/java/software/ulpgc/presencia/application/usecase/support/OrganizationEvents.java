package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.model.event.MemberAdded;
import software.ulpgc.presencia.application.model.event.MemberRemoved;
import software.ulpgc.presencia.application.model.event.MemberRoleChanged;
import software.ulpgc.presencia.application.model.event.OrganizationCreated;
import software.ulpgc.presencia.application.model.event.OrganizationEvent;

import java.time.Instant;
import java.util.UUID;

public final class OrganizationEvents {

    private OrganizationEvents() {
    }

    public static OrganizationEvent created(Organization organization) {
        return new OrganizationCreated(newId(), organization.createdAt(),
                organization.createdBy(), organization.organizationId());
    }

    public static OrganizationEvent memberAdded(String callerId, Membership member) {
        return new MemberAdded(newId(), member.joinedAt(), callerId,
                member.organizationId(), member.personId(), member.role());
    }

    public static OrganizationEvent roleChanged(Instant now, String callerId, Membership member, Role newRole) {
        return new MemberRoleChanged(newId(), now, callerId,
                member.organizationId(), member.personId(), member.role(), newRole);
    }

    public static OrganizationEvent memberRemoved(Instant now, String callerId, Membership member) {
        return new MemberRemoved(newId(), now, callerId, member.organizationId(), member.personId());
    }

    private static String newId() {
        return UUID.randomUUID().toString();
    }
}
