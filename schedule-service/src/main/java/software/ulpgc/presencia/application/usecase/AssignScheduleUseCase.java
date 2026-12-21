package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.ScheduleAccessRules;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ScheduleAssignmentStore;
import software.ulpgc.presencia.application.ports.persistence.ScheduleStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.AssignmentsReader;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.ScheduleIdReader;
import software.ulpgc.presencia.application.usecase.support.AssignmentBatchChecks;
import software.ulpgc.presencia.application.usecase.support.AssignmentEvents;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.ScheduleViolationOutput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static software.ulpgc.presencia.application.usecase.support.RequiredInput.field;

public class AssignScheduleUseCase implements UseCase {

    private final MembershipDirectory directory;
    private final ScheduleAssignmentStore assignments;
    private final AssignmentBatchChecks checks;
    private final AssignmentEvents events;

    public AssignScheduleUseCase(Clock clock, MembershipDirectory directory, ScheduleStore schedules,
                                 ScheduleAssignmentStore assignments, EventPublisher publisher) {
        this.directory = directory;
        this.assignments = assignments;
        this.checks = new AssignmentBatchChecks(directory, schedules, assignments);
        this.events = new AssignmentEvents(clock, publisher);
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> scheduleId = ScheduleIdReader.from(input);
        Optional<Output> invalid = RequiredInput.check(callerId,
                field("organizationId", organizationId), field("scheduleId", scheduleId));
        return invalid.orElseGet(() -> readAssignments(input, callerId.get(), organizationId.get(), scheduleId.get()));
    }

    private Output readAssignments(Input input, String callerId, String organizationId, String scheduleId) {
        Optional<List<Assignment>> requested = AssignmentsReader.from(input, organizationId, scheduleId);
        Optional<Output> invalid = RequiredInput.checkFields(field("assignments", requested));
        return invalid.orElseGet(() -> ScheduleViolationOutput.guard(() -> assign(callerId, organizationId, scheduleId, requested.get())));
    }

    private Output assign(String callerId, String organizationId, String scheduleId, List<Assignment> requested) {
        ScheduleAccessRules.validateAdmin(directory.roleOf(callerId, organizationId));
        checks.validate(organizationId, scheduleId, requested);
        assignments.saveAll(requested, callerId);
        events.publishAll(callerId, requested);
        return created(requested);
    }

    private Output created(List<Assignment> requested) {
        return UseCaseOutput.body(201, Map.of("assignmentIds", requested.stream().map(Assignment::assignmentId).toList()));
    }
}
