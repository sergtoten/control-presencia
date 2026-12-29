package software.ulpgc.presencia.application.model;

import java.time.Instant;

public record Membership(String personId, String organizationId, Role role, Instant joinedAt) {

    public static Membership create(String personId, String organizationId, Role role,  Instant now) {
        return new Membership(personId, organizationId, role, now);
    }

    public Membership changeRole(Role role) {
        return new Membership(personId,  organizationId, role, joinedAt);
    }

    public boolean isAdmin() {
        return role.isAdmin();
    }
}
