package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.exception.ScheduleNotFound;
import software.ulpgc.presencia.application.domain.rules.ExpectedSlotsRules;
import software.ulpgc.presencia.application.domain.rules.ScheduleAccessRules;
import software.ulpgc.presencia.application.domain.rules.ScheduleRules;
import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.persistence.ScheduleAssignmentStore;
import software.ulpgc.presencia.application.ports.persistence.ScheduleExceptionStore;
import software.ulpgc.presencia.application.ports.persistence.ScheduleStore;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.DateReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.PersonIdReader;
import software.ulpgc.presencia.application.usecase.support.ExpectedSlotsView;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.ScheduleViolationOutput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static software.ulpgc.presencia.application.usecase.support.RequiredInput.field;

// Orden de prioridad: excepción de la persona > excepción de toda la organización > horario asignado.
// La excepción de toda la organización solo afecta a quien tiene una asignación ese día.
public class ExpectedSlotsUseCase implements UseCase {

    private final MembershipDirectory directory;
    private final ScheduleStore schedules;
    private final ScheduleAssignmentStore assignments;
    private final ScheduleExceptionStore exceptions;

    public ExpectedSlotsUseCase(MembershipDirectory directory, ScheduleStore schedules,
                                ScheduleAssignmentStore assignments, ScheduleExceptionStore exceptions) {
        this.directory = directory;
        this.schedules = schedules;
        this.assignments = assignments;
        this.exceptions = exceptions;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> personId = PersonIdReader.from(input);
        Optional<LocalDate> date = DateReader.from(input);
        Optional<Output> invalid = RequiredInput.check(callerId,
                field("organizationId", organizationId), field("personId", personId), field("date", date));
        return invalid.orElseGet(() -> ScheduleViolationOutput.guard(
                () -> expected(callerId.get(), organizationId.get(), personId.get(), date.get())));
    }

    private Output expected(String callerId, String organizationId, String personId, LocalDate date) {
        ScheduleAccessRules.validateRead(directory.roleOf(callerId, organizationId), callerId, personId);
        List<TimeSlot> slots = slotsOn(organizationId, personId, date);
        return UseCaseOutput.body(200, ExpectedSlotsView.of(personId, date, slots));
    }

    private List<TimeSlot> slotsOn(String organizationId, String personId, LocalDate date) {
        return ExpectedSlotsRules.resolve(personId, date,
                exceptions.exceptionsOn(organizationId, date),
                assignments.assignmentsOf(organizationId, personId),
                assignment -> scheduledSlots(assignment, date));
    }

    private List<TimeSlot> scheduledSlots(Assignment assignment, LocalDate date) {
        Schedule schedule = schedules.findBy(assignment.scheduleId()).orElseThrow(ScheduleNotFound::new);
        return ScheduleRules.of(schedule.type()).slotsOn(date, schedule, assignment);
    }
}
