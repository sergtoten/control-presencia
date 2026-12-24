package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.domain.exception.*;

import java.time.LocalDate;
import java.util.Optional;

public class PresenceAccessRules {
    private static final String ADMIN = "ADMIN";
    private static final String MANAGER = "MANAGER";

    private PresenceAccessRules() {
    }

    public static void validateMember(Optional<String> role) {
        if (role.isEmpty()) throw new NotAMember();
    }

    public static void validateRead(Optional<String> callerRole, String callerId, String personId) {
        validateMember(callerRole);
        if (!isSupervisor(callerRole.get()) && !callerId.equals(personId)) throw new NotAllowedToRead();
    }

    public static void validateRegister(Optional<String> callerRole, Optional<String> personRole,
                                        LocalDate date, LocalDate today) {
        validateMember(callerRole);
        if (!isSupervisor(callerRole.get())) throw new NotAllowedToRegisterIncident();
        if (personRole.isEmpty()) throw new PersonNotAMember();
        if (date.isAfter(today)) throw new FutureIncidentDate();
    }

    private static boolean isSupervisor(String role) {
        return role.equals(ADMIN) || role.equals(MANAGER);
    }
}
