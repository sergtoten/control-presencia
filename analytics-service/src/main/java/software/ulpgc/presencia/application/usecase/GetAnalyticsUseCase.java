package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.AnalyticsAccessRules;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.persistence.AnalyticsStore;
import software.ulpgc.presencia.application.usecase.input.DateReader;
import software.ulpgc.presencia.application.usecase.input.UuidReader;
import software.ulpgc.presencia.application.usecase.support.AnalyticsView;
import software.ulpgc.presencia.application.usecase.support.AnalyticsViolationOutput;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.time.LocalDate;
import java.util.Optional;

public class GetAnalyticsUseCase implements UseCase {

    private static final int MAX_DAYS = 366;

    private final MembershipDirectory directory;
    private final MartProjector projector;
    private final AnalyticsStore store;

    public GetAnalyticsUseCase(MembershipDirectory directory, MartProjector projector, AnalyticsStore store) {
        this.directory = directory;
        this.projector = projector;
        this.store = store;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = UuidReader.from(input, "callerId");
        Optional<String> organizationId = UuidReader.from(input, "organizationId");
        Optional<LocalDate> from = DateReader.from(input, "from");
        Optional<LocalDate> to = DateReader.from(input, "to");
        return validateAndRead(callerId, organizationId, from, to);
    }

    private Output validateAndRead(Optional<String> callerId, Optional<String> organizationId, Optional<LocalDate> from,
            Optional<LocalDate> to) {
        return RequiredInput.check(callerId,
                        RequiredInput.field("organizationId", organizationId),
                        RequiredInput.field("from", from),
                        RequiredInput.field("to", to))
                .orElseGet(() -> AnalyticsViolationOutput.guard(() ->
                        read(callerId.get(), organizationId.get(), from.get(), to.get())));
    }

    private Output read(String callerId, String organizationId, LocalDate from, LocalDate to) {
        if (to.isBefore(from) || !to.isBefore(from.plusDays(MAX_DAYS))) return UseCaseOutput.badRequest("to");
        AnalyticsAccessRules.validateRead(directory.roleOf(callerId, organizationId));
        return output(organizationId, from, to);
    }

    private Output output(String organizationId, LocalDate from, LocalDate to) {
        projector.catchUp();
        return UseCaseOutput.body(200, AnalyticsView.of(
                store.attendance(organizationId, from, to),
                store.activity(organizationId, from, to),
                store.incidents(organizationId, from, to)));
    }
}
