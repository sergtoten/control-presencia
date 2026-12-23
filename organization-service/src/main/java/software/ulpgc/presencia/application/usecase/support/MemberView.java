package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.Membership;

public record MemberView(String personId, String role, String joinedAt) {

    public static MemberView of(Membership membership) {
        return new MemberView(membership.personId(), membership.role().name(), membership.joinedAt().toString());
    }
}
