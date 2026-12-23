package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.ScheduleType;
import software.ulpgc.presencia.application.model.event.ScheduleDefined;

import static org.assertj.core.api.Assertions.assertThat;
import software.ulpgc.presencia.application.usecase.Doubles.Events;
import software.ulpgc.presencia.application.usecase.Doubles.InMemorySchedules;

import static software.ulpgc.presencia.application.usecase.Doubles.*;

class DefineScheduleUseCaseTest {

    private static final String[] OFFICE = {
            "callerId", ADMIN, "organizationId", ORG, "name", "Oficina", "type", "CONTINUOUS",
            "days", "[\"MONDAY\",\"TUESDAY\"]", "slots", "[{\"start\":\"08:00\",\"end\":\"15:00\"}]"};

    private final InMemorySchedules schedules = new InMemorySchedules();
    private final Events events = new Events();
    private final DefineScheduleUseCase useCase = new DefineScheduleUseCase(CLOCK, directory(), schedules, events,
            new software.ulpgc.presencia.infrastructure.adapters.deserializer.DaysJsonDeserializer(), new software.ulpgc.presencia.infrastructure.adapters.deserializer.SlotsJsonDeserializer());

    private UseCase.Output define(String... overrides) {
        return useCase.execute(Inputs.with(OFFICE, overrides));
    }

    @Test
    void definesAScheduleAndPublishesTheEvent() {
        UseCase.Output output = define();
        assertThat(output.status()).isEqualTo(201);
        assertThat(schedules.all()).hasSize(1);
        assertThat(body(output)).contains(schedules.all().getFirst().scheduleId());
        assertThat(events.published()).singleElement().isInstanceOfSatisfying(ScheduleDefined.class, event -> {
            assertThat(event.personId()).isEqualTo(ADMIN);
            assertThat(event.organizationId()).isEqualTo(ORG);
            assertThat(event.type()).isEqualTo(ScheduleType.CONTINUOUS);
            assertThat(event.occurredAt()).isEqualTo(CLOCK.now());
        });
    }

    @Test
    void rejectsADuplicatedName() {
        define();
        assertThat(define().status()).isEqualTo(409);
        assertThat(schedules.all()).hasSize(1);
    }

    @Test
    void anEmployeeCannotDefineSchedules() {
        assertThat(define("callerId", EMPLOYEE).status()).isEqualTo(403);
        assertThat(schedules.all()).isEmpty();
        assertThat(events.published()).isEmpty();
    }

    @Test
    void aPersonOutsideTheOrganizationCannotDefineSchedules() {
        assertThat(define("callerId", STRANGER).status()).isEqualTo(403);
    }

    @Test
    void rejectsSlotsThatDoNotFitTheType() {
        assertThat(define("type", "SPLIT").status()).isEqualTo(400);
        assertThat(schedules.all()).isEmpty();
    }

    @Test
    void rejectsAMissingCaller() {
        assertThat(define("callerId", null).status()).isEqualTo(401);
    }

    @Test
    void rejectsMalformedInput() {
        assertThat(define("slots", "{nope").status()).isEqualTo(400);
        assertThat(define("type", "WEEKEND").status()).isEqualTo(400);
        assertThat(define("organizationId", "x").status()).isEqualTo(400);
    }
}
