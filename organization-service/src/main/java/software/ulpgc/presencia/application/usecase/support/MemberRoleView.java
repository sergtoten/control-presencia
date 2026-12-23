package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.Membership;

public record MemberRoleView(String organizationId, String memberId, String role) {

    public static MemberRoleView of(Membership membership) {
        return new MemberRoleView(membership.organizationId(), membership.personId(), membership.role().name());
    }
}
