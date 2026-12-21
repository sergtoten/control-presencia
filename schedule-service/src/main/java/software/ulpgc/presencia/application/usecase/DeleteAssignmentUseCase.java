package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.exception.AssignmentNotFound;
import software.ulpgc.presencia.application.domain.rules.ScheduleAccessRules;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.model.event.AssignmentRemoved;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ScheduleAssignmentStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.AssignmentIdReader;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.ScheduleViolationOutput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static software.ulpgc.presencia.application.usecase.support.RequiredInput.field;

public class DeleteAssignmentUseCase implements UseCase {

    private final Clock clock;
    private final MembershipDirectory directory;
    private final ScheduleAssignmentStore assignments;
    private final EventPublisher publisher;

    public DeleteAssignmentUseCase(Clock clock, MembershipDirectory directory, ScheduleAssignmentStore assignments,
                                   EventPublisher publisher) {
        this.clock = clock;
        this.directory = directory;
        this.assignments = assignments;
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> assignmentId = AssignmentIdReader.from(input);
        Optional<Output> invalid = RequiredInput.check(callerId,
                field("organizationId", organizationId), field("assignmentId", assignmentId));
        return invalid.orElseGet(() -> ScheduleViolationOutput.guard(
                () -> delete(callerId.get(), organizationId.get(), assignmentId.get())));
    }

    private Output delete(String callerId, String organizationId, String assignmentId) {
        ScheduleAccessRules.validateAdmin(directory.roleOf(callerId, organizationId));
        Assignment assignment = assignments.findBy(assignmentId)
                .filter(found -> found.organizationId().equals(organizationId))
                .orElseThrow(AssignmentNotFound::new);
        assignments.delete(assignmentId);
        publisher.publish(removed(callerId, assignment));
        return UseCaseOutput.body(200, Map.of("assignmentId", assignmentId));
    }

    private AssignmentRemoved removed(String callerId, Assignment assignment) {
        return new AssignmentRemoved(UUID.randomUUID().toString(), clock.now(), callerId,
                assignment.organizationId(), assignment.assignmentId(), assignment.personId());
    }
}
