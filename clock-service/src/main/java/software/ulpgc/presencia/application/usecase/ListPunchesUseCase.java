package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.ClockAccessRules;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.persistence.PunchStore;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.ListPunchesForm;
import software.ulpgc.presencia.application.usecase.support.ClockViolationOutput;
import software.ulpgc.presencia.application.usecase.support.PunchView;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

public class ListPunchesUseCase implements UseCase {
    private final ZoneId zone;
    private final MembershipDirectory directory;
    private final PunchStore punchStore;

    public ListPunchesUseCase(ZoneId zone, MembershipDirectory directory, PunchStore punchStore) {
        this.zone = zone;
        this.directory = directory;
        this.punchStore = punchStore;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        ListPunchesForm form = ListPunchesForm.from(input);
        return validateAndList(callerId, form);
    }

    private Output validateAndList(Optional<String> callerId, ListPunchesForm form) {
        return RequiredInput.check(callerId, form.fields())
                .orElseGet(() -> ClockViolationOutput.guard(() -> listPunches(callerId.get(),
                        form.organizationId().get(), form.personId().get(), form.from().get(), form.to().get())));
    }

    private Output listPunches(String callerId, String organizationId, String personId, LocalDate from, LocalDate to) {
        if (to.isBefore(from)) return UseCaseOutput.badRequest("to");
        ClockAccessRules.validateRead(directory.roleOf(callerId, organizationId), callerId, personId);
        return listPeriod(organizationId, personId, from, to);
    }

    private Output listPeriod(String organizationId, String personId, LocalDate from, LocalDate to) {
        Instant start = from.atStartOfDay(zone).toInstant();
        Instant end = to.plusDays(1).atStartOfDay(zone).toInstant();
        return respondWithPunches(organizationId, personId, start, end);
    }

    private Output respondWithPunches(String organizationId, String personId, Instant start, Instant end) {
        return UseCaseOutput.body(200, punchStore.punchOf(organizationId, personId, start, end)
                .stream().map(PunchView::of).toList());
    }
}
