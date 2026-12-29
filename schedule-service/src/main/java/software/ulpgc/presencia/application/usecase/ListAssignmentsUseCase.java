package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.ScheduleViolationOutput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;
import software.ulpgc.presencia.application.usecase.support.AssignmentView;
import software.ulpgc.presencia.application.domain.rules.ScheduleAccessRules;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.persistence.ScheduleAssignmentStore;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.PersonIdReader;

import java.util.Optional;


public class ListAssignmentsUseCase implements UseCase {

    private final MembershipDirectory directory;
    private final ScheduleAssignmentStore assignments;

    public ListAssignmentsUseCase(MembershipDirectory directory, ScheduleAssignmentStore assignments) {
        this.directory = directory;
        this.assignments = assignments;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> personId = PersonIdReader.from(input);
        return validateAndList(callerId, organizationId, personId);
    }

    private Output validateAndList(Optional<String> callerId, Optional<String> organizationId,
            Optional<String> personId) {
        return RequiredInput.check(callerId,
                        RequiredInput.field("organizationId", organizationId),
                        RequiredInput.field("personId", personId))
                .orElseGet(() -> ScheduleViolationOutput.guard(() ->
                        listAssignments(callerId.get(), organizationId.get(), personId.get())));
    }

    private Output listAssignments(String callerId, String organizationId, String personId) {
        ScheduleAccessRules.validateRead(directory.roleOf(callerId, organizationId), callerId, personId);
        return UseCaseOutput.body(200, assignments.assignmentsOf(organizationId, personId).stream().map(AssignmentView::of).toList());
    }
}
