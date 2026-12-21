package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.assignment.PeriodAssignment;
import software.ulpgc.presencia.application.model.event.AssignmentRemoved;
import software.ulpgc.presencia.application.usecase.Doubles.Events;
import software.ulpgc.presencia.application.usecase.Doubles.InMemoryAssignments;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.usecase.Doubles.*;

class DeleteAssignmentUseCaseTest {

    private static final String OTHER_ORG = "00000000-0000-0000-0000-0000000000a9";

    private final InMemoryAssignments assignments = new InMemoryAssignments();
    private final Events events = new Events();
    private final DeleteAssignmentUseCase useCase = new DeleteAssignmentUseCase(CLOCK, directory(), assignments, events);
    private final PeriodAssignment stored = PeriodAssignment.create(ORG, EMPLOYEE, "schedule",
            LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31));

    private UseCase.Output delete(String callerId, String organizationId, String assignmentId) {
        return useCase.execute(Inputs.of("callerId", callerId, "organizationId", organizationId, "assignmentId", assignmentId));
    }

    private void store() {
        assignments.saveAll(List.of(stored), ADMIN);
    }

    @Test
    void anAdminDeletesAnAssignmentAndTheEventIsPublished() {
        store();
        UseCase.Output output = delete(ADMIN, ORG, stored.assignmentId());
        assertThat(output.status()).isEqualTo(200);
        assertThat(assignments.all()).isEmpty();
        assertThat(events.published()).singleElement().isInstanceOfSatisfying(AssignmentRemoved.class, event -> {
            assertThat(event.personId()).isEqualTo(ADMIN);
            assertThat(event.assigneeId()).isEqualTo(EMPLOYEE);
            assertThat(event.assignmentId()).isEqualTo(stored.assignmentId());
            assertThat(event.organizationId()).isEqualTo(ORG);
        });
    }

    @Test
    void anEmployeeCannotDelete() {
        store();
        assertThat(delete(EMPLOYEE, ORG, stored.assignmentId()).status()).isEqualTo(403);
        assertThat(assignments.all()).hasSize(1);
        assertThat(events.published()).isEmpty();
    }

    @Test
    void aMissingAssignmentIsNotFound() {
        assertThat(delete(ADMIN, ORG, "00000000-0000-0000-0000-000000000123").status()).isEqualTo(404);
        assertThat(events.published()).isEmpty();
    }

    @Test
    void anAssignmentOfAnotherOrganizationIsNotFound() {
        store();
        assertThat(delete(ADMIN, OTHER_ORG, stored.assignmentId()).status()).isEqualTo(404);
        assertThat(assignments.all()).hasSize(1);
    }

    @Test
    void rejectsAMissingCaller() {
        store();
        assertThat(useCase.execute(Inputs.of("organizationId", ORG, "assignmentId", stored.assignmentId())).status()).isEqualTo(401);
    }

    @Test
    void rejectsAMalformedAssignmentId() {
        assertThat(delete(ADMIN, ORG, "zzz").status()).isEqualTo(400);
    }
}
