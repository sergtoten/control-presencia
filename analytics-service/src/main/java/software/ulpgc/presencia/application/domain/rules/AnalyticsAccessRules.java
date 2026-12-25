package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAllowedToRead;

import java.util.Optional;

/** The summaries show everybody, so only managers and admins read them. */
public final class AnalyticsAccessRules {

    private AnalyticsAccessRules() {
    }

    public static void validateRead(Optional<String> callerRole) {
        String role = callerRole.orElseThrow(NotAMember::new);
        if (!role.equals("ADMIN") && !role.equals("MANAGER")) throw new NotAllowedToRead();
    }
}
