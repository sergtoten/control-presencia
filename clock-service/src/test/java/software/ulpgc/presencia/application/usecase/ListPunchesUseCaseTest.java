package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.ClockOrigin;
import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.Punch;
import software.ulpgc.presencia.application.usecase.Doubles.InMemoryPunches;
import software.ulpgc.presencia.application.usecase.support.PunchView;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.usecase.Doubles.*;

class ListPunchesUseCaseTest {

    private final InMemoryPunches punches = new InMemoryPunches();
    private final ListPunchesUseCase useCase = new ListPunchesUseCase(java.time.ZoneId.of("Atlantic/Canary"), directory(), punches);

    private void punched(String instant) {
        punches.save(Punch.create(ORG, EMPLOYEE, ClockType.IN, Instant.parse(instant), ClockOrigin.CODE));
    }

    private UseCase.Output list(String caller, String from, String to) {
        return useCase.execute(Inputs.of("callerId", caller, "organizationId", ORG, "personId", EMPLOYEE,
                "from", from, "to", to));
    }

    @SuppressWarnings("unchecked")
    private static List<String> instants(UseCase.Output output) {
        return ((List<PunchView>) output.body()).stream().map(PunchView::occurredAt).toList();
    }

    @Test
    void includesTheWholeLastDayInOrder() {
        punched("2027-01-06T22:59:00Z");
        punched("2027-01-05T08:00:00Z");
        UseCase.Output output = list(EMPLOYEE, "2027-01-05", "2027-01-06");
        assertThat(output.status()).isEqualTo(200);
        assertThat(instants(output)).containsExactly("2027-01-05T08:00:00Z", "2027-01-06T22:59:00Z");
    }

    @Test
    void daysStartAtMidnightInTheCanaryIslands() {
        punched("2027-01-04T23:59:00Z");
        punched("2027-01-05T00:00:00Z");
        punched("2027-01-06T00:00:00Z");
        assertThat(instants(list(EMPLOYEE, "2027-01-05", "2027-01-05"))).containsExactly("2027-01-05T00:00:00Z");
    }

    @Test
    void returnsAnEmptyListWhenThereAreNoPunches() {
        assertThat(instants(list(EMPLOYEE, "2027-01-05", "2027-01-05"))).isEmpty();
    }

    @Test
    void rejectsAnEndBeforeTheStart() {
        assertThat(list(EMPLOYEE, "2027-01-06", "2027-01-05").status()).isEqualTo(400);
    }

    @Test
    void rejectsAMissingDate() {
        assertThat(list(EMPLOYEE, "2027-01-05", "mañana").status()).isEqualTo(400);
    }

    @Test
    void anAdminCanReadTheHistoryOfSomeoneElse() {
        assertThat(list(ADMIN, "2027-01-05", "2027-01-05").status()).isEqualTo(200);
    }

    @Test
    void anEmployeeCannotReadTheHistoryOfSomeoneElse() {
        assertThat(list(EMPLOYEE_2, "2027-01-05", "2027-01-05").status()).isEqualTo(403);
    }
}
