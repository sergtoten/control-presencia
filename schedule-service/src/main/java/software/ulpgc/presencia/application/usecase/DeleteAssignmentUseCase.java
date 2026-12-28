package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.ScheduleViolationOutput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;
import software.ulpgc.presencia.application.usecase.support.AssignmentIdView;
import software.ulpgc.presencia.application.usecase.support.ScheduleEvents;
import software.ulpgc.presencia.application.domain.exception.AssignmentNotFound;
import software.ulpgc.presencia.application.domain.rules.ScheduleAccessRules;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ScheduleAssignmentStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.AssignmentIdReader;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;

import java.util.Optional;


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
        return validateAndDelete(callerId, organizationId, assignmentId);
    }

    private Output validateAndDelete(Optional<String> callerId, Optional<String> organizationId,
            Optional<String> assignmentId) {
        return RequiredInput.check(callerId,
                        RequiredInput.field("organizationId", organizationId),
                        RequiredInput.field("assignmentId", assignmentId))
                .orElseGet(() -> ScheduleViolationOutput.guard(() ->
                        delete(callerId.get(), organizationId.get(), assignmentId.get())));
    }

    private Output delete(String callerId, String organizationId, String assignmentId) {
        ScheduleAccessRules.validateAdmin(directory.roleOf(callerId, organizationId));
        Assignment assignment = assignments.findBy(assignmentId)
                .filter(found -> found.organizationId().equals(organizationId))
                .orElseThrow(AssignmentNotFound::new);
        assignments.delete(assignmentId);
        publisher.publish(ScheduleEvents.assignmentRemoved(clock.now(), callerId, assignment));
        return UseCaseOutput.body(200, new AssignmentIdView(assignmentId));
    }
}
