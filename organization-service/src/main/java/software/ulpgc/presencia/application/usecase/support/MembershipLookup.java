package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Role;

import java.time.Instant;
import java.util.List;

public final class MembershipLookup {

    private MembershipLookup() {
    }

    public static Membership memberOrUnknown(List<Membership> memberships, String personId, String organizationId, Instant now) {
        return memberships.stream()
                .filter(m -> m.personId().equals(personId))
                .findFirst()
                .orElseGet(() -> Membership.create(personId, organizationId, Role.EMPLOYEE, now));
    }
}
