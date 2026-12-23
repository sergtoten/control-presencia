package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.event.ExceptionAdded;
import software.ulpgc.presencia.application.usecase.Doubles.Events;
import software.ulpgc.presencia.application.usecase.Doubles.InMemoryExceptions;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.usecase.Doubles.*;

class AddExceptionUseCaseTest {

    private static final String[] HOLIDAY = {"callerId", ADMIN, "organizationId", ORG, "date", "2027-01-06", "slots", "[]"};

    private final InMemoryExceptions exceptions = new InMemoryExceptions();
    private final Events events = new Events();
    private final AddExceptionUseCase useCase = new AddExceptionUseCase(CLOCK, directory(), exceptions, events, new software.ulpgc.presencia.infrastructure.adapters.deserializer.SlotsJsonDeserializer());

    private UseCase.Output add(String... overrides) {
        return useCase.execute(Inputs.with(HOLIDAY, overrides));
    }

    @Test
    void addsAnExceptionForTheWholeOrganization() {
        UseCase.Output output = add();
        assertThat(output.status()).isEqualTo(201);
        assertThat(exceptions.all()).singleElement().satisfies(exception -> {
            assertThat(exception.personId()).isEmpty();
            assertThat(exception.date()).isEqualTo(LocalDate.of(2027, 1, 6));
        });
        assertThat(events.published()).singleElement().isInstanceOfSatisfying(ExceptionAdded.class, event -> {
            assertThat(event.assigneeId()).isEmpty();
            assertThat(event.personId()).isEqualTo(ADMIN);
        });
    }

    @Test
    void addsAPersonalException() {
        UseCase.Output output = add("assigneeId", EMPLOYEE, "slots", "[{\"start\":\"09:00\",\"end\":\"12:00\"}]");
        assertThat(output.status()).isEqualTo(201);
        assertThat(exceptions.all().getFirst().personId()).contains(EMPLOYEE);
        assertThat(exceptions.all().getFirst().slots()).hasSize(1);
    }

    @Test
    void rejectsAnAssigneeThatIsNotAMember() {
        assertThat(add("assigneeId", STRANGER).status()).isEqualTo(404);
        assertThat(exceptions.all()).isEmpty();
    }

    @Test
    void anEmployeeCannotAddExceptions() {
        assertThat(add("callerId", EMPLOYEE).status()).isEqualTo(403);
    }

    @Test
    void rejectsAMalformedAssigneeId() {
        assertThat(add("assigneeId", "zzz").status()).isEqualTo(400);
    }
}
