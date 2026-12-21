package software.ulpgc.presencia.application.usecase;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.ScheduleException;
import software.ulpgc.presencia.application.model.assignment.DayAssignment;
import software.ulpgc.presencia.application.model.assignment.PeriodAssignment;
import software.ulpgc.presencia.application.usecase.Doubles.InMemoryAssignments;
import software.ulpgc.presencia.application.usecase.Doubles.InMemoryExceptions;
import software.ulpgc.presencia.application.usecase.Doubles.InMemorySchedules;
import software.ulpgc.presencia.application.usecase.support.ExpectedSlotsView;
import software.ulpgc.presencia.application.usecase.support.SlotView;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.usecase.Doubles.*;

class ExpectedSlotsUseCaseTest {

    private static final LocalDate MONDAY = LocalDate.of(2027, 1, 4);
    private static final LocalDate SUNDAY = LocalDate.of(2027, 1, 3);

    private final InMemorySchedules schedules = new InMemorySchedules();
    private final InMemoryAssignments assignments = new InMemoryAssignments();
    private final InMemoryExceptions exceptions = new InMemoryExceptions();
    private final ExpectedSlotsUseCase useCase = new ExpectedSlotsUseCase(directory(), schedules, assignments, exceptions);
    private final Schedule office = office();

    ExpectedSlotsUseCaseTest() {
        schedules.save(office, ADMIN);
        assignments.saveAll(List.of(PeriodAssignment.create(ORG, EMPLOYEE, office.scheduleId(),
                LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31))), ADMIN);
    }

    private UseCase.Output ask(String caller, String person, LocalDate date) {
        return useCase.execute(Inputs.of("callerId", caller, "organizationId", ORG, "personId", person, "date", date.toString()));
    }

    private List<String> starts(UseCase.Output output) {
        return new Gson().fromJson(body(output), ExpectedSlotsView.class).slots().stream().map(SlotView::start).toList();
    }

    @Test
    void aWorkingDayReturnsTheScheduledSlot() {
        UseCase.Output output = ask(EMPLOYEE, EMPLOYEE, MONDAY);
        assertThat(output.status()).isEqualTo(200);
        assertThat(starts(output)).containsExactly("08:00");
    }

    @Test
    void aDayOffReturnsNothing() {
        assertThat(starts(ask(EMPLOYEE, EMPLOYEE, SUNDAY))).isEmpty();
    }

    @Test
    void aDateOutsideTheAssignmentReturnsNothing() {
        assertThat(starts(ask(EMPLOYEE, EMPLOYEE, LocalDate.of(2027, 2, 1)))).isEmpty();
    }

    @Test
    void anOrganizationWideHolidayEmptiesTheDay() {
        exceptions.save(ScheduleException.create(ORG, Optional.empty(), MONDAY, List.of()), ADMIN);
        assertThat(starts(ask(EMPLOYEE, EMPLOYEE, MONDAY))).isEmpty();
    }

    @Test
    void aPersonalExceptionBeatsTheOrganizationWideOne() {
        exceptions.save(ScheduleException.create(ORG, Optional.empty(), MONDAY, List.of()), ADMIN);
        exceptions.save(ScheduleException.create(ORG, Optional.of(EMPLOYEE), MONDAY, List.of(slot("09:00", "12:00"))), ADMIN);
        assertThat(starts(ask(EMPLOYEE, EMPLOYEE, MONDAY))).containsExactly("09:00");
    }

    @Test
    void anOrganizationWideExceptionDoesNotGiveSlotsToSomeoneWithoutAssignment() {
        exceptions.save(ScheduleException.create(ORG, Optional.empty(), MONDAY, List.of(slot("09:00", "12:00"))), ADMIN);
        assertThat(starts(ask(ADMIN, EMPLOYEE_2, MONDAY))).isEmpty();
    }

    @Test
    void aNightShiftIsReturnedOnTheDayItStarts() {
        Schedule hospital = hospital();
        schedules.save(hospital, ADMIN);
        assignments.saveAll(List.of(DayAssignment.create(ORG, EMPLOYEE_2, hospital.scheduleId(), LocalDate.of(2027, 2, 3), "noche")), ADMIN);
        assertThat(starts(ask(ADMIN, EMPLOYEE_2, LocalDate.of(2027, 2, 3)))).containsExactly("22:00");
        assertThat(starts(ask(ADMIN, EMPLOYEE_2, LocalDate.of(2027, 2, 4)))).isEmpty();
    }

    @Test
    void anEmployeeCannotAskForAnotherPerson() {
        assertThat(ask(EMPLOYEE_2, EMPLOYEE, MONDAY).status()).isEqualTo(403);
    }
}
