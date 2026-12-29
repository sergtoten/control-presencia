package software.ulpgc.presencia.application.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.domain.exception.AssigneeNotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAllowedToRead;
import software.ulpgc.presencia.application.domain.exception.NotAnAdmin;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ScheduleAccessRulesTest {

    private static final Optional<String> ADMIN = Optional.of("ADMIN");
    private static final Optional<String> MANAGER = Optional.of("MANAGER");
    private static final Optional<String> EMPLOYEE = Optional.of("EMPLOYEE");

    @Test
    void aPersonWithoutRoleIsNotAMember() {
        assertThatThrownBy(() -> ScheduleAccessRules.validateMember(Optional.empty())).isInstanceOf(NotAMember.class);
        assertThatThrownBy(() -> ScheduleAccessRules.validateAdmin(Optional.empty())).isInstanceOf(NotAMember.class);
        assertThatThrownBy(() -> ScheduleAccessRules.validateRead(Optional.empty(), "a", "a")).isInstanceOf(NotAMember.class);
    }

    @Test
    void anAssigneeMustHaveARole() {
        assertThatThrownBy(() -> ScheduleAccessRules.validateAssignee(Optional.empty())).isInstanceOf(AssigneeNotAMember.class);
        assertThatCode(() -> ScheduleAccessRules.validateAssignee(EMPLOYEE)).doesNotThrowAnyException();
    }

    @Test
    void anyRoleIsAMember() {
        assertThatCode(() -> ScheduleAccessRules.validateMember(EMPLOYEE)).doesNotThrowAnyException();
    }

    @Test
    void onlyAnAdminPassesTheAdminCheck() {
        assertThatCode(() -> ScheduleAccessRules.validateAdmin(ADMIN)).doesNotThrowAnyException();
        assertThatThrownBy(() -> ScheduleAccessRules.validateAdmin(MANAGER)).isInstanceOf(NotAnAdmin.class);
        assertThatThrownBy(() -> ScheduleAccessRules.validateAdmin(EMPLOYEE)).isInstanceOf(NotAnAdmin.class);
    }

    @Test
    void anEmployeeCanReadHisOwnData() {
        assertThatCode(() -> ScheduleAccessRules.validateRead(EMPLOYEE, "p1", "p1")).doesNotThrowAnyException();
    }

    @Test
    void adminsAndManagersCanReadOthers() {
        assertThatCode(() -> ScheduleAccessRules.validateRead(ADMIN, "p1", "p2")).doesNotThrowAnyException();
        assertThatCode(() -> ScheduleAccessRules.validateRead(MANAGER, "p1", "p2")).doesNotThrowAnyException();
    }

    @Test
    void anEmployeeCannotReadOthers() {
        assertThatThrownBy(() -> ScheduleAccessRules.validateRead(EMPLOYEE, "p1", "p2")).isInstanceOf(NotAllowedToRead.class);
    }
}
