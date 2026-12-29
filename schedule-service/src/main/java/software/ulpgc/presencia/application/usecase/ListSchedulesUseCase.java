package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.ScheduleViolationOutput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;
import software.ulpgc.presencia.application.usecase.support.ScheduleView;
import software.ulpgc.presencia.application.domain.rules.ScheduleAccessRules;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.persistence.ScheduleStore;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;

import java.util.Optional;


public class ListSchedulesUseCase implements UseCase {

    private final MembershipDirectory directory;
    private final ScheduleStore schedules;

    public ListSchedulesUseCase(MembershipDirectory directory, ScheduleStore schedules) {
        this.directory = directory;
        this.schedules = schedules;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        return validateAndList(callerId, organizationId);
    }

    private Output validateAndList(Optional<String> callerId, Optional<String> organizationId) {
        return RequiredInput.check(callerId,
                        RequiredInput.field("organizationId", organizationId))
                .orElseGet(() -> ScheduleViolationOutput.guard(() ->
                        listSchedules(callerId.get(), organizationId.get())));
    }

    private Output listSchedules(String callerId, String organizationId) {
        ScheduleAccessRules.validateMember(directory.roleOf(callerId, organizationId));
        return UseCaseOutput.body(200, schedules.schedulesOf(organizationId).stream().map(ScheduleView::of).toList());
    }
}
