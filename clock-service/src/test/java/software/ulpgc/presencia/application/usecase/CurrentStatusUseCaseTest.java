package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.ClockOrigin;
import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.Punch;
import software.ulpgc.presencia.application.usecase.Doubles.InMemoryPunches;
import software.ulpgc.presencia.application.usecase.support.StatusView;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.usecase.Doubles.*;

class CurrentStatusUseCaseTest {

    private final InMemoryPunches punches = new InMemoryPunches();
    private final CurrentStatusUseCase useCase = new CurrentStatusUseCase(directory(), punches);

    private void punched(ClockType type, String instant) {
        punches.save(Punch.create(ORG, EMPLOYEE, type, Instant.parse(instant), ClockOrigin.CODE));
    }

    private UseCase.Output statusOfEmployee(String caller) {
        return useCase.execute(Inputs.of("callerId", caller, "organizationId", ORG, "personId", EMPLOYEE));
    }

    @Test
    void isPresentSinceTheLastEntry() {
        punched(ClockType.IN, "2027-01-05T08:00:00Z");
        UseCase.Output output = statusOfEmployee(EMPLOYEE);
        assertThat(output.status()).isEqualTo(200);
        assertThat(output.body()).isEqualTo(new StatusView(EMPLOYEE, true, "2027-01-05T08:00:00Z"));
    }

    @Test
    void isAbsentAfterTheExit() {
        punched(ClockType.IN, "2027-01-05T08:00:00Z");
        punched(ClockType.OUT, "2027-01-05T09:00:00Z");
        assertThat(statusOfEmployee(EMPLOYEE).body()).isEqualTo(new StatusView(EMPLOYEE, false, null));
    }

    @Test
    void isAbsentWithoutPunches() {
        assertThat(statusOfEmployee(EMPLOYEE).body()).isEqualTo(new StatusView(EMPLOYEE, false, null));
    }

    @Test
    void aManagerCanReadTheStatusOfSomeoneElse() {
        assertThat(statusOfEmployee(MANAGER).status()).isEqualTo(200);
    }

    @Test
    void anEmployeeCannotReadTheStatusOfSomeoneElse() {
        assertThat(statusOfEmployee(EMPLOYEE_2).status()).isEqualTo(403);
    }
}
