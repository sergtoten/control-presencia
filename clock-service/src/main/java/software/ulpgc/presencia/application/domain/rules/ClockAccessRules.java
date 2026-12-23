package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAllowedToGenerate;
import software.ulpgc.presencia.application.domain.exception.NotAllowedToRead;

import java.util.Optional;

public class ClockAccessRules {

    private static final String ADMIN = "ADMIN";
    private static final String MANAGER = "MANAGER";

    private ClockAccessRules() {
    }

    public static void validateMember(Optional<String> role) {
        if (role.isEmpty()) throw new NotAMember();
    }

    public static void validateRead(Optional<String> callerRole, String callerId, String personId) {
        validateMember(callerRole);
        if (!isSupervisor(callerRole.get()) && !callerId.equals(personId)) throw new NotAllowedToRead();
    }

    public static void validateGenerate(Optional<String> callerRole) {
        validateMember(callerRole);
        if (!isSupervisor(callerRole.get())) throw new NotAllowedToGenerate();
    }

    private static boolean isSupervisor(String role) {
        return role.equals(ADMIN) || role.equals(MANAGER);
    }

}
