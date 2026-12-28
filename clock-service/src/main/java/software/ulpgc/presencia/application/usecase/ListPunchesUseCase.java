package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.ClockAccessRules;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.persistence.PunchStore;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.DateReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.PersonIdReader;
import software.ulpgc.presencia.application.usecase.support.ClockViolationOutput;
import software.ulpgc.presencia.application.usecase.support.PunchView;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

public class ListPunchesUseCase implements UseCase {
    private static final ZoneId ZONE = ZoneId.of("Atlantic/Canary");
    private final MembershipDirectory directory;
    private final PunchStore punchStore;

    public ListPunchesUseCase(MembershipDirectory directory, PunchStore punchStore) {
        this.directory = directory;
        this.punchStore = punchStore;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> personId = PersonIdReader.from(input);
        Optional<LocalDate> from = DateReader.fromDate(input);
        Optional<LocalDate> to = DateReader.toDate(input);
        return validateAndList(callerId, organizationId, personId, from, to);
    }

    private Output validateAndList(Optional<String> callerId, Optional<String> organizationId,
            Optional<String> personId, Optional<LocalDate> from, Optional<LocalDate> to) {
        return RequiredInput.check(callerId,
                RequiredInput.field("organizationId", organizationId)
                , RequiredInput.field("personId", personId)
                , RequiredInput.field("from", from)
                , RequiredInput.field("to", to)
        ).orElseGet(() -> ClockViolationOutput.guard(() ->
                listPunches(callerId.get(), organizationId.get(), personId.get(), from.get(), to.get())
        ));
    }

    private Output listPunches(String callerId, String organizationId, String personId, LocalDate from, LocalDate to) {
        if (to.isBefore(from)) return UseCaseOutput.badRequest("to");
        ClockAccessRules.validateRead(directory.roleOf(callerId, organizationId), callerId, personId);
        Instant start = from.atStartOfDay(ZONE).toInstant();
        Instant end = to.plusDays(1).atStartOfDay(ZONE).toInstant();
        return response(organizationId, personId, start, end);
    }

    private Output response(String organizationId, String personId, Instant start, Instant end) {
        return UseCaseOutput.body(200, punchStore.punchOf(organizationId, personId, start, end)
                .stream().map(PunchView::of).toList());
    }
}
