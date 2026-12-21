package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.ScheduleException;
import software.ulpgc.presencia.application.model.event.ExceptionRemoved;
import software.ulpgc.presencia.application.usecase.Doubles.Events;
import software.ulpgc.presencia.application.usecase.Doubles.InMemoryExceptions;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.usecase.Doubles.*;

class DeleteExceptionUseCaseTest {

    private static final String OTHER_ORG = "00000000-0000-0000-0000-0000000000a9";
    private static final LocalDate HOLIDAY = LocalDate.of(2027, 1, 6);

    private final InMemoryExceptions exceptions = new InMemoryExceptions();
    private final Events events = new Events();
    private final DeleteExceptionUseCase useCase = new DeleteExceptionUseCase(CLOCK, directory(), exceptions, events);

    private ScheduleException store(Optional<String> personId) {
        ScheduleException exception = ScheduleException.create(ORG, personId, HOLIDAY, List.of());
        exceptions.save(exception, ADMIN);
        return exception;
    }

    private UseCase.Output delete(String callerId, String organizationId, String exceptionId) {
        return useCase.execute(Inputs.of("callerId", callerId, "organizationId", organizationId, "exceptionId", exceptionId));
    }

    @Test
    void anAdminDeletesAnExceptionAndTheEventIsPublished() {
        ScheduleException stored = store(Optional.empty());
        assertThat(delete(ADMIN, ORG, stored.exceptionId()).status()).isEqualTo(200);
        assertThat(exceptions.all()).isEmpty();
        assertThat(events.published()).singleElement().isInstanceOfSatisfying(ExceptionRemoved.class, event -> {
            assertThat(event.personId()).isEqualTo(ADMIN);
            assertThat(event.exceptionId()).isEqualTo(stored.exceptionId());
            assertThat(event.date()).isEqualTo(HOLIDAY);
            assertThat(event.assigneeId()).isEmpty();
        });
    }

    @Test
    void theEventCarriesThePersonOfAPersonalException() {
        ScheduleException stored = store(Optional.of(EMPLOYEE));
        delete(ADMIN, ORG, stored.exceptionId());
        assertThat(events.published()).singleElement().isInstanceOfSatisfying(ExceptionRemoved.class,
                event -> assertThat(event.assigneeId()).contains(EMPLOYEE));
    }

    @Test
    void anEmployeeCannotDelete() {
        ScheduleException stored = store(Optional.empty());
        assertThat(delete(EMPLOYEE, ORG, stored.exceptionId()).status()).isEqualTo(403);
        assertThat(exceptions.all()).hasSize(1);
        assertThat(events.published()).isEmpty();
    }

    @Test
    void aMissingExceptionIsNotFound() {
        assertThat(delete(ADMIN, ORG, "00000000-0000-0000-0000-000000000123").status()).isEqualTo(404);
        assertThat(events.published()).isEmpty();
    }

    @Test
    void rejectsAMissingCaller() {
        ScheduleException stored = store(Optional.empty());
        assertThat(useCase.execute(Inputs.of("organizationId", ORG, "exceptionId", stored.exceptionId())).status()).isEqualTo(401);
    }

    @Test
    void rejectsAMalformedExceptionId() {
        assertThat(delete(ADMIN, ORG, "zzz").status()).isEqualTo(400);
    }
}
