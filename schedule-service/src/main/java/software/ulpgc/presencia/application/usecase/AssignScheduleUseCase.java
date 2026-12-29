package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.usecase.support.AssignmentBatchChecks;
import software.ulpgc.presencia.application.usecase.support.AssignmentIdsView;
import software.ulpgc.presencia.application.usecase.support.ScheduleEvents;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.ScheduleViolationOutput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;
import software.ulpgc.presencia.application.domain.rules.ScheduleAccessRules;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ScheduleAssignmentStore;
import software.ulpgc.presencia.application.ports.persistence.ScheduleStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.AssignmentEntry;
import software.ulpgc.presencia.application.usecase.input.AssignmentsReader;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.ScheduleIdReader;

import java.util.List;
import java.util.Optional;


public class AssignScheduleUseCase implements UseCase {

    private final Deserializer<List<AssignmentEntry>> assignmentsDeserializer;
    private final MembershipDirectory directory;
    private final ScheduleAssignmentStore assignments;
    private final AssignmentBatchChecks checks;
    private final EventPublisher publisher;
    private final Clock clock;

    public AssignScheduleUseCase(Clock clock, MembershipDirectory directory, ScheduleStore schedules,
                                 ScheduleAssignmentStore assignments, EventPublisher publisher,
                                 Deserializer<List<AssignmentEntry>> assignmentsDeserializer) {
        this.assignmentsDeserializer = assignmentsDeserializer;
        this.directory = directory;
        this.assignments = assignments;
        this.checks = new AssignmentBatchChecks(directory, schedules, assignments);
        this.publisher = publisher;
        this.clock = clock;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> scheduleId = ScheduleIdReader.from(input);
        return validateAndAssign(input, callerId, organizationId, scheduleId);
    }

    private Output validateAndAssign(Input input, Optional<String> callerId, Optional<String> organizationId,
            Optional<String> scheduleId) {
        return RequiredInput.check(callerId,
                        RequiredInput.field("organizationId", organizationId),
                        RequiredInput.field("scheduleId", scheduleId))
                .orElseGet(() -> readAndAssign(input, callerId.get(), organizationId.get(), scheduleId.get()));
    }

    private Output readAndAssign(Input input, String callerId, String organizationId, String scheduleId) {
        Optional<List<Assignment>> requested = AssignmentsReader.from(input, organizationId, scheduleId, assignmentsDeserializer);
        return RequiredInput.checkFields(RequiredInput.field("assignments", requested))
                .orElseGet(() -> ScheduleViolationOutput.guard(() ->
                        assignSchedule(callerId, organizationId, scheduleId, requested.get())));
    }

    private Output assignSchedule(String callerId, String organizationId, String scheduleId, List<Assignment> requested) {
        ScheduleAccessRules.validateAdmin(directory.roleOf(callerId, organizationId));
        checks.validate(organizationId, scheduleId, requested);
        return saveAndRespond(callerId, requested);
    }

    private Output saveAndRespond(String callerId, List<Assignment> requested) {
        assignments.saveAll(requested, callerId);
        publishAssigned(callerId, requested);
        return respondWithIds(requested);
    }

    private void publishAssigned(String callerId, List<Assignment> requested) {
        requested.forEach(assignment ->
                publisher.publish(ScheduleEvents.assigned(clock.now(), callerId, assignment)));
    }

    private Output respondWithIds(List<Assignment> requested) {
        return UseCaseOutput.body(201, new AssignmentIdsView(requested.stream().map(Assignment::assignmentId).toList()));
    }
}
