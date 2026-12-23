package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.ClockCode;
import software.ulpgc.presencia.application.model.ClockOrigin;
import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.Punch;
import software.ulpgc.presencia.application.model.event.ClockRecorded;
import software.ulpgc.presencia.application.model.event.ClockRejected;
import software.ulpgc.presencia.application.usecase.Doubles.Events;
import software.ulpgc.presencia.application.usecase.Doubles.InMemoryCodes;
import software.ulpgc.presencia.application.usecase.Doubles.InMemoryPunches;
import software.ulpgc.presencia.application.usecase.Doubles.MovableClock;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.usecase.Doubles.*;

class RecordClockUseCaseTest {

    private static final String CODE = "123456";

    private final MovableClock clock = new MovableClock();
    private final InMemoryCodes codes = new InMemoryCodes();
    private final InMemoryPunches punches = new InMemoryPunches();
    private final Events events = new Events();
    private final RecordClockUseCase useCase = new RecordClockUseCase(clock, directory(), codes, punches, events);

    RecordClockUseCaseTest() {
        codes.save(ClockCode.create(CODE, ORG, clock.now()));
    }

    private UseCase.Output punch(String caller, String code, String type) {
        return useCase.execute(Inputs.of("callerId", caller, "organizationId", ORG,
                "code", code, "type", type, "origin", "QR"));
    }

    private void assertRejected(UseCase.Output output, int status, String reason) {
        assertThat(output.status()).isEqualTo(status);
        assertThat(error(output)).isEqualTo(reason);
        assertThat(events.published()).last()
                .isInstanceOfSatisfying(ClockRejected.class, event -> assertThat(event.reason()).isEqualTo(reason));
    }

    @Test
    void recordsAnEntryWithItsOriginAndTheCurrentTime() {
        assertThat(punch(EMPLOYEE, CODE, "IN").status()).isEqualTo(201);
        assertThat(punches.all()).singleElement()
                .extracting(Punch::personId, Punch::type, Punch::origin, Punch::occurredAt)
                .containsExactly(EMPLOYEE, ClockType.IN, ClockOrigin.QR, clock.now());
        assertThat(events.published()).singleElement().isInstanceOf(ClockRecorded.class);
    }

    @Test
    void recordsAnExitAfterAnEntry() {
        punch(EMPLOYEE, CODE, "IN");
        assertThat(punch(EMPLOYEE, CODE, "OUT").status()).isEqualTo(201);
        assertThat(punches.all()).hasSize(2);
    }

    @Test
    void severalPeopleShareTheSameCode() {
        punch(EMPLOYEE, CODE, "IN");
        assertThat(punch(EMPLOYEE_2, CODE, "IN").status()).isEqualTo(201);
    }

    @Test
    void rejectsAnUnknownCode() {
        assertRejected(punch(EMPLOYEE, "000000", "IN"), 400, "Invalid or expired code");
        assertThat(punches.all()).isEmpty();
    }

    @Test
    void rejectsACodeExactlyWhenItExpires() {
        clock.advance(Duration.ofSeconds(60));
        assertRejected(punch(EMPLOYEE, CODE, "IN"), 400, "Invalid or expired code");
        assertThat(punches.all()).isEmpty();
    }

    @Test
    void rejectsASecondEntryInARow() {
        punch(EMPLOYEE, CODE, "IN");
        assertRejected(punch(EMPLOYEE, CODE, "IN"), 409, "Already clocked in");
        assertThat(punches.all()).hasSize(1);
    }

    @Test
    void rejectsAnExitWithoutEntry() {
        assertRejected(punch(EMPLOYEE, CODE, "OUT"), 409, "Not clocked in");
        assertThat(punches.all()).isEmpty();
    }

    @Test
    void rejectsSomeoneOutsideTheOrganization() {
        assertRejected(punch(STRANGER, CODE, "IN"), 403, "Not a member");
        assertThat(punches.all()).isEmpty();
    }

    @Test
    void rejectsIncompleteDataWithoutPublishing() {
        assertThat(punch(EMPLOYEE, CODE, "XX").status()).isEqualTo(400);
        assertThat(punch(EMPLOYEE, "12", "IN").status()).isEqualTo(400);
        assertThat(events.published()).isEmpty();
    }
}
