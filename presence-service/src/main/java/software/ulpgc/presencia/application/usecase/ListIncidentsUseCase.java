package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.PresenceAccessRules;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.persistence.IncidentStore;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.DateReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.PersonIdReader;
import software.ulpgc.presencia.application.usecase.support.IncidentView;
import software.ulpgc.presencia.application.usecase.support.PresenceViolationOutput;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.time.LocalDate;
import java.util.Optional;

public class ListIncidentsUseCase implements UseCase {
    private final MembershipDirectory directory;
    private final IncidentStore incidentStore;

    public ListIncidentsUseCase(MembershipDirectory directory, IncidentStore incidentStore) {
        this.directory = directory;
        this.incidentStore = incidentStore;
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
                        RequiredInput.field("organizationId", organizationId),
                        RequiredInput.field("personId", personId),
                        RequiredInput.field("from", from),
                        RequiredInput.field("to", to))
                .orElseGet(() -> PresenceViolationOutput.guard(() ->
                        list(callerId.get(), organizationId.get(), personId.get(), from.get(), to.get())));
    }

    private Output list(String callerId, String organizationId, String personId, LocalDate from, LocalDate to) {
        if (to.isBefore(from)) return UseCaseOutput.badRequest("to");
        PresenceAccessRules.validateRead(directory.roleOf(callerId, organizationId), callerId, personId);
        return UseCaseOutput.body(200, incidentStore.incidentsOf(organizationId, personId, from, to)
                .stream().map(IncidentView::of).toList());
    }
}
