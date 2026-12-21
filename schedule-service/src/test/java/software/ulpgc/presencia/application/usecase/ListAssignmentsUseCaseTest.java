package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.assignment.DayAssignment;
import software.ulpgc.presencia.application.model.assignment.PeriodAssignment;
import software.ulpgc.presencia.application.usecase.Doubles.InMemoryAssignments;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.usecase.Doubles.*;

class ListAssignmentsUseCaseTest {

    private static final String SCHEDULE = "00000000-0000-0000-0000-0000000000c0";

    private final InMemoryAssignments assignments = new InMemoryAssignments();
    private final ListAssignmentsUseCase useCase = new ListAssignmentsUseCase(directory(), assignments);

    ListAssignmentsUseCaseTest() {
        assignments.saveAll(List.of(
                PeriodAssignment.create(ORG, EMPLOYEE, SCHEDULE, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31)),
                DayAssignment.create(ORG, EMPLOYEE, SCHEDULE, LocalDate.of(2027, 2, 3), "noche")), ADMIN);
    }

    private UseCase.Output list(String caller, String person) {
        return useCase.execute(Inputs.of("callerId", caller, "organizationId", ORG, "personId", person));
    }

    @Test
    void anEmployeeSeesHisOwnAssignments() {
        UseCase.Output output = list(EMPLOYEE, EMPLOYEE);
        assertThat(output.status()).isEqualTo(200);
        assertThat(body(output)).contains("2027-01-31").contains("noche");
    }

    @Test
    void anEmployeeCannotSeeAnotherOnes() {
        assertThat(list(EMPLOYEE_2, EMPLOYEE).status()).isEqualTo(403);
    }

    @Test
    void anAdminSeesAnotherPersonsAssignments() {
        assertThat(list(ADMIN, EMPLOYEE).status()).isEqualTo(200);
    }
}
