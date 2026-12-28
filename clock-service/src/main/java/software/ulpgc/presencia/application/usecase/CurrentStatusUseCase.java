package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.ClockAccessRules;
import software.ulpgc.presencia.application.usecase.support.StatusView;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.persistence.PunchStore;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.PersonIdReader;
import software.ulpgc.presencia.application.usecase.support.ClockViolationOutput;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;

import java.util.Optional;

public class CurrentStatusUseCase implements UseCase {
    private final MembershipDirectory directory;
    private final PunchStore punchStore;

    public CurrentStatusUseCase(MembershipDirectory directory, PunchStore punchStore) {
        this.directory = directory;
        this.punchStore = punchStore;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> personId = PersonIdReader.from(input);
        return validateAndGetStatus(callerId, organizationId, personId);
    }

    private Output validateAndGetStatus(Optional<String> callerId, Optional<String> organizationId,
            Optional<String> personId) {
        return RequiredInput.check(callerId,
                RequiredInput.field("organizationId", organizationId)
                , RequiredInput.field("personId", personId)
                ).orElseGet(() -> ClockViolationOutput.guard(() ->
                    currentStatus(callerId.get(), organizationId.get(), personId.get())
                ));
    }

    private Output currentStatus(String callerId, String organizationId, String personId) {
        ClockAccessRules.validateRead(directory.roleOf(callerId, organizationId), callerId, personId);
        return UseCaseOutput.body(200, StatusView.of(personId, punchStore.lastOf(organizationId, personId)));
    }
}
