package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.domain.exception.AssigneeNotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAllowedToRead;
import software.ulpgc.presencia.application.domain.exception.NotAnAdmin;

import java.util.Optional;

public final class ScheduleAccessRules {

    private static final String ADMIN = "ADMIN";
    private static final String MANAGER = "MANAGER";

    private ScheduleAccessRules() {
    }

    public static void validateMember(Optional<String> role) {
        if (role.isEmpty()) throw new NotAMember();
    }

    public static void validateAssignee(Optional<String> role) {
        if (role.isEmpty()) throw new AssigneeNotAMember();
    }

    public static void validateAdmin(Optional<String> role) {
        validateMember(role);
        if (!role.get().equals(ADMIN)) throw new NotAnAdmin();
    }

    public static void validateRead(Optional<String> role, String callerId, String personId) {
        validateMember(role);
        boolean supervisor = role.get().equals(ADMIN) || role.get().equals(MANAGER);
        if (!supervisor && !callerId.equals(personId)) throw new NotAllowedToRead();
    }
}
