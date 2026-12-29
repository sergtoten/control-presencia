package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.PresenceAccessRules;
import software.ulpgc.presencia.application.model.DayReport;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.DateReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.PersonIdReader;
import software.ulpgc.presencia.application.usecase.support.DayReportView;
import software.ulpgc.presencia.application.usecase.support.DayReports;
import software.ulpgc.presencia.application.usecase.support.PresenceViolationOutput;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.time.LocalDate;
import java.util.Optional;

public class DailyReportUseCase implements UseCase {
    private final MembershipDirectory directory;
    private final DayReports reports;

    public DailyReportUseCase(MembershipDirectory directory, DayReports reports) {
        this.directory = directory;
        this.reports = reports;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> personId = PersonIdReader.from(input);
        Optional<LocalDate> date = DateReader.from(input);
        return validateAndReport(callerId, organizationId, personId, date);
    }

    private Output validateAndReport(Optional<String> callerId, Optional<String> organizationId,
            Optional<String> personId, Optional<LocalDate> date) {
        return RequiredInput.check(callerId,
                        RequiredInput.field("organizationId", organizationId),
                        RequiredInput.field("personId", personId),
                        RequiredInput.field("date", date))
                .orElseGet(() -> PresenceViolationOutput.guard(() ->
                        reportDay(callerId.get(), organizationId.get(), personId.get(), date.get())));
    }

    private Output reportDay(String callerId, String organizationId, String personId, LocalDate date) {
        PresenceAccessRules.validateRead(directory.roleOf(callerId, organizationId), callerId, personId);
        DayReport report = reports.between(callerId, organizationId, personId, date, date).getFirst();
        return UseCaseOutput.body(200, DayReportView.of(report));
    }
}
