package software.ulpgc.presencia.application.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.domain.exception.FutureIncidentDate;
import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAllowedToRead;
import software.ulpgc.presencia.application.domain.exception.NotAllowedToRegisterIncident;
import software.ulpgc.presencia.application.domain.exception.PersonNotAMember;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PresenceAccessRulesTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 14);
    private static final Optional<String> EMPLOYEE = Optional.of("EMPLOYEE");
    private static final Optional<String> MANAGER = Optional.of("MANAGER");
    private static final Optional<String> ADMIN = Optional.of("ADMIN");

    @Test
    void employeeReadsOwnData() {
        assertThatCode(() -> PresenceAccessRules.validateRead(EMPLOYEE, "ana", "ana"))
                .doesNotThrowAnyException();
    }

    @Test
    void employeeCannotReadOthers() {
        assertThatThrownBy(() -> PresenceAccessRules.validateRead(EMPLOYEE, "ana", "luis"))
                .isInstanceOf(NotAllowedToRead.class);
    }

    @Test
    void managerAndAdminReadOthers() {
        assertThatCode(() -> PresenceAccessRules.validateRead(MANAGER, "ana", "luis"))
                .doesNotThrowAnyException();
        assertThatCode(() -> PresenceAccessRules.validateRead(ADMIN, "ana", "luis"))
                .doesNotThrowAnyException();
    }

    @Test
    void nonMemberCannotRead() {
        assertThatThrownBy(() -> PresenceAccessRules.validateRead(Optional.empty(), "ana", "ana"))
                .isInstanceOf(NotAMember.class);
    }

    @Test
    void managerAndAdminRegisterIncidents() {
        assertThatCode(() -> PresenceAccessRules.validateRegister(MANAGER, EMPLOYEE, TODAY, TODAY))
                .doesNotThrowAnyException();
        assertThatCode(() -> PresenceAccessRules.validateRegister(ADMIN, EMPLOYEE, TODAY.minusDays(1), TODAY))
                .doesNotThrowAnyException();
    }

    @Test
    void employeeCannotRegisterIncidents() {
        assertThatThrownBy(() -> PresenceAccessRules.validateRegister(EMPLOYEE, EMPLOYEE, TODAY, TODAY))
                .isInstanceOf(NotAllowedToRegisterIncident.class);
    }

    @Test
    void nonMemberCannotRegisterIncidents() {
        assertThatThrownBy(() -> PresenceAccessRules.validateRegister(Optional.empty(), EMPLOYEE, TODAY, TODAY))
                .isInstanceOf(NotAMember.class);
    }

    @Test
    void incidentRequiresThePersonToBeAMember() {
        assertThatThrownBy(() -> PresenceAccessRules.validateRegister(ADMIN, Optional.empty(), TODAY, TODAY))
                .isInstanceOf(PersonNotAMember.class);
    }

    @Test
    void incidentCannotBeInTheFuture() {
        assertThatThrownBy(() -> PresenceAccessRules.validateRegister(ADMIN, EMPLOYEE, TODAY.plusDays(1), TODAY))
                .isInstanceOf(FutureIncidentDate.class);
    }
}
