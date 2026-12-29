package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.PresenceAccessRules;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.PersonPeriodForm;
import software.ulpgc.presencia.application.usecase.support.DayReportView;
import software.ulpgc.presencia.application.usecase.support.DayReports;
import software.ulpgc.presencia.application.usecase.support.PresenceViolationOutput;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.time.LocalDate;
import java.util.Optional;

public class PeriodReportUseCase implements UseCase {
    private static final int MAX_DAYS = 31;
    private final MembershipDirectory directory;
    private final DayReports reports;

    public PeriodReportUseCase(MembershipDirectory directory, DayReports reports) {
        this.directory = directory;
        this.reports = reports;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        PersonPeriodForm form = PersonPeriodForm.from(input);
        return validateAndReport(callerId, form);
    }

    private Output validateAndReport(Optional<String> callerId, PersonPeriodForm form) {
        return RequiredInput.check(callerId, form.fields())
                .orElseGet(() -> PresenceViolationOutput.guard(() -> reportPeriod(callerId.get(),
                        form.organizationId().get(), form.personId().get(), form.from().get(), form.to().get())));
    }

    private Output reportPeriod(String callerId, String organizationId, String personId, LocalDate from, LocalDate to) {
        if (to.isBefore(from) || !to.isBefore(from.plusDays(MAX_DAYS))) return UseCaseOutput.badRequest("to");
        PresenceAccessRules.validateRead(directory.roleOf(callerId, organizationId), callerId, personId);
        return respondWithReports(callerId, organizationId, personId, from, to);
    }

    private Output respondWithReports(String callerId, String organizationId, String personId, LocalDate from, LocalDate to) {
        return UseCaseOutput.body(200, reports.between(callerId, organizationId, personId, from, to)
                .stream().map(DayReportView::of).toList());
    }

}
