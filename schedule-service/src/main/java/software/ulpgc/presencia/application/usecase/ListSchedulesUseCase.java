package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.ScheduleAccessRules;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.persistence.ScheduleStore;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.ScheduleView;
import software.ulpgc.presencia.application.usecase.support.ScheduleViolationOutput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.util.Optional;

import static software.ulpgc.presencia.application.usecase.support.RequiredInput.field;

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
        Optional<Output> invalid = RequiredInput.check(callerId, field("organizationId", organizationId));
        return invalid.orElseGet(() -> ScheduleViolationOutput.guard(() -> list(callerId.get(), organizationId.get())));
    }

    private Output list(String callerId, String organizationId) {
        ScheduleAccessRules.validateMember(directory.roleOf(callerId, organizationId));
        return UseCaseOutput.list(200, schedules.schedulesOf(organizationId).stream().map(ScheduleView::of).toList());
    }
}
