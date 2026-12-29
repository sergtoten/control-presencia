package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Role;

import java.util.List;

public class MembershipRules {

    private final MembershipGuard guard;

    public MembershipRules(List<Membership> memberships) {
        this.guard = new MembershipGuard(memberships);
    }

    public void validateAdmin(String callerId) {
        guard.requireAdmin(callerId);
    }

    public void validateAdd(String callerId, Membership newMember) {
        guard.requireAdmin(callerId);
        guard.requireNotMember(newMember);
        guard.requireAdminSlotFor(newMember.role());
    }

    public void validateChangeRole(String callerId, Membership member, Role newRole) {
        guard.requireAdmin(callerId);
        guard.requireMember(member.personId());
        if (!member.isAdmin()) guard.requireAdminSlotFor(newRole);
        if (!newRole.isAdmin()) guard.requireNotLastAdmin(member);
    }

    public void validateRemove(String callerId, Membership member) {
        guard.requireAdmin(callerId);
        guard.requireMember(member.personId());
        guard.requireNotLastAdmin(member);
    }

    public void validateList(String callerId) {
        guard.requireMember(callerId);
    }
}
