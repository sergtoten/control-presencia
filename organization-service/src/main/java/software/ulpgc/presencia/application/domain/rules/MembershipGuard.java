package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.domain.exception.AdminLimitReached;
import software.ulpgc.presencia.application.domain.exception.AlreadyMember;
import software.ulpgc.presencia.application.domain.exception.LastAdmin;
import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAnAdmin;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Role;

import java.util.List;
import java.util.Optional;

public final class MembershipGuard {

    private static final int MAX_ADMINS = 2;

    private final List<Membership> memberships;

    public MembershipGuard(List<Membership> memberships) {
        this.memberships = List.copyOf(memberships);
    }

    void requireAdmin(String callerId) {
        Membership caller = find(callerId).orElseThrow(NotAMember::new);
        if (!caller.isAdmin()) throw new NotAnAdmin();
    }

    void requireMember(String personId) {
        if (find(personId).isEmpty()) throw new NotAMember();
    }

    void requireNotMember(Membership member) {
        if (find(member.personId()).isPresent()) throw new AlreadyMember();
    }

    void requireAdminSlotFor(Role role) {
        if (role.isAdmin() && adminsAmount() >= MAX_ADMINS) throw new AdminLimitReached();
    }

    void requireNotLastAdmin(Membership member) {
        if (member.isAdmin() && adminsAmount() == 1) throw new LastAdmin();
    }

    private Optional<Membership> find(String personId) {
        return memberships.stream()
                .filter(membership -> membership.personId().equals(personId))
                .findFirst();
    }

    private int adminsAmount() {
        return (int) memberships.stream()
                .filter(Membership::isAdmin)
                .count();
    }
}
