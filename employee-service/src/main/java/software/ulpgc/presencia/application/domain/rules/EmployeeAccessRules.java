package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAllowedToRead;
import software.ulpgc.presencia.application.domain.exception.NotAnAdmin;
import software.ulpgc.presencia.application.domain.exception.PersonNotAMember;
import software.ulpgc.presencia.application.model.Role;

import java.util.Optional;

public class EmployeeAccessRules {

    private EmployeeAccessRules() {
    }

    public static void validateList(Optional<Role> callerRole) {
        if (!isSupervisor(requireMember(callerRole))) throw new NotAllowedToRead();
    }

    public static void validateRead(String callerId, Optional<Role> callerRole,
                                    String personId, Optional<Role> personRole) {
        Role caller = requireMember(callerRole);
        if (!isSupervisor(caller) && !callerId.equals(personId)) throw new NotAllowedToRead();
        requirePerson(personRole);
    }

    public static void validateEdit(Optional<Role> callerRole, Optional<Role> personRole) {
        if (requireMember(callerRole) != Role.ADMIN) throw new NotAnAdmin();
        requirePerson(personRole);
    }

    public static boolean canSeeDni(String callerId, Role callerRole, String personId) {
        return callerRole == Role.ADMIN || callerId.equals(personId);
    }

    private static Role requireMember(Optional<Role> callerRole) {
        return callerRole.orElseThrow(NotAMember::new);
    }

    private static void requirePerson(Optional<Role> personRole) {
        if (personRole.isEmpty()) throw new PersonNotAMember();
    }

    private static boolean isSupervisor(Role role) {
        return role == Role.ADMIN || role == Role.MANAGER;
    }
}
