package software.ulpgc.presencia.application.usecase;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.assignment.PeriodAssignment;
import software.ulpgc.presencia.application.model.event.ScheduleAssigned;
import software.ulpgc.presencia.application.usecase.Doubles.Events;
import software.ulpgc.presencia.application.usecase.Doubles.InMemoryAssignments;
import software.ulpgc.presencia.application.usecase.Doubles.InMemorySchedules;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.usecase.Doubles.*;

class AssignScheduleUseCaseTest {

    private final InMemorySchedules schedules = new InMemorySchedules();
    private final InMemoryAssignments assignments = new InMemoryAssignments();
    private final Events events = new Events();
    private final AssignScheduleUseCase useCase = new AssignScheduleUseCase(CLOCK, directory(), schedules, assignments, events, new software.ulpgc.presencia.infrastructure.adapters.deserializer.AssignmentsJsonDeserializer());
    private final Schedule office = office();
    private final Schedule hospital = hospital();

    AssignScheduleUseCaseTest() {
        schedules.save(office, ADMIN);
        schedules.save(hospital, ADMIN);
    }

    private static String period(String person, String from, String to) {
        return "{\"personId\":\"" + person + "\",\"from\":\"" + from + "\",\"to\":\"" + to + "\"}";
    }

    private static String day(String person, String date, String shift) {
        return "{\"personId\":\"" + person + "\",\"date\":\"" + date + "\"" + (shift == null ? "" : ",\"shift\":\"" + shift + "\"") + "}";
    }

    private UseCase.Output assign(String caller, Schedule schedule, String... entries) {
        return useCase.execute(Inputs.of("callerId", caller, "organizationId", ORG, "scheduleId", schedule.scheduleId(),
                "assignments", "[" + String.join(",", entries) + "]"));
    }

    @Test
    void assignsABatchAndPublishesOneEventPerAssignment() {
        UseCase.Output output = assign(ADMIN, office,
                period(EMPLOYEE, "2027-01-01", "2027-01-31"), period(EMPLOYEE_2, "2027-01-01", "2027-01-31"));
        assertThat(output.status()).isEqualTo(201);
        assertThat(assignments.all()).hasSize(2);
        assertThat(events.published()).hasSize(2).allSatisfy(event -> assertThat(event).isInstanceOf(ScheduleAssigned.class));
    }

    @Test
    void rejectsAnOverlapWithAnExistingAssignment() {
        assign(ADMIN, office, period(EMPLOYEE, "2027-01-01", "2027-01-31"));
        assertThat(assign(ADMIN, office, period(EMPLOYEE, "2027-01-20", "2027-02-10")).status()).isEqualTo(409);
        assertThat(assignments.all()).hasSize(1);
    }

    @Test
    void rejectsAnOverlapInsideTheSameBatch() {
        UseCase.Output output = assign(ADMIN, office,
                period(EMPLOYEE, "2027-03-01", "2027-03-10"), period(EMPLOYEE, "2027-03-05", "2027-03-15"));
        assertThat(output.status()).isEqualTo(409);
        assertThat(assignments.all()).isEmpty();
    }

    @Test
    void rejectsAnEntryThatDoesNotMatchTheScheduleType() {
        assertThat(assign(ADMIN, office, day(EMPLOYEE, "2027-05-01", "noche")).status()).isEqualTo(400);
    }

    @Test
    void assignsAShiftOnADay() {
        assertThat(assign(ADMIN, hospital, day(EMPLOYEE, "2027-02-03", "noche")).status()).isEqualTo(201);
    }

    @Test
    void rejectsAShiftThatTheScheduleDoesNotHave() {
        assertThat(assign(ADMIN, hospital, day(EMPLOYEE, "2027-02-03", "tarde")).status()).isEqualTo(400);
    }

    @Test
    void rejectsAPersonThatIsNotAMember() {
        assertThat(assign(ADMIN, office, period(STRANGER, "2027-06-01", "2027-06-05")).status()).isEqualTo(404);
    }

    @Test
    void rejectsAnUnknownSchedule() {
        UseCase.Output output = useCase.execute(Inputs.of("callerId", ADMIN, "organizationId", ORG,
                "scheduleId", "00000000-0000-0000-0000-000000000999",
                "assignments", "[" + period(EMPLOYEE, "2027-01-01", "2027-01-31") + "]"));
        assertThat(output.status()).isEqualTo(404);
    }

    @Test
    void rejectsAScheduleOfAnotherOrganization() {
        Schedule foreign = Schedule.create("Otra", "00000000-0000-0000-0000-0000000000a9",
                office.type(), office.slots(), office.days());
        schedules.save(foreign, ADMIN);
        assertThat(assign(ADMIN, foreign, period(EMPLOYEE, "2027-01-01", "2027-01-31")).status()).isEqualTo(404);
    }

    @Test
    void aFailingBatchSavesNothing() {
        assignments.saveAll(java.util.List.of(PeriodAssignment.create(ORG, EMPLOYEE_2, office.scheduleId(),
                LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31))), ADMIN);
        UseCase.Output output = assign(ADMIN, office,
                period(EMPLOYEE, "2027-01-01", "2027-01-31"), period(EMPLOYEE_2, "2027-01-10", "2027-01-20"));
        assertThat(output.status()).isEqualTo(409);
        assertThat(assignments.all()).hasSize(1);
        assertThat(events.published()).isEmpty();
    }

    @Test
    void anEmployeeCannotAssign() {
        assertThat(assign(EMPLOYEE, office, period(EMPLOYEE, "2027-01-01", "2027-01-31")).status()).isEqualTo(403);
    }
}
