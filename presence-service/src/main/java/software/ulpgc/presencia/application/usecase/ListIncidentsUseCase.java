package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.PresenceAccessRules;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.persistence.IncidentStore;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.PersonPeriodForm;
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
        PersonPeriodForm form = PersonPeriodForm.from(input);
        return validateAndList(callerId, form);
    }

    private Output validateAndList(Optional<String> callerId, PersonPeriodForm form) {
        return RequiredInput.check(callerId, form.fields())
                .orElseGet(() -> PresenceViolationOutput.guard(() -> listIncidents(callerId.get(),
                        form.organizationId().get(), form.personId().get(), form.from().get(), form.to().get())));
    }

    private Output listIncidents(String callerId, String organizationId, String personId, LocalDate from, LocalDate to) {
        if (to.isBefore(from)) return UseCaseOutput.badRequest("to");
        PresenceAccessRules.validateRead(directory.roleOf(callerId, organizationId), callerId, personId);
        return respondWithIncidents(organizationId, personId, from, to);
    }

    private Output respondWithIncidents(String organizationId, String personId, LocalDate from, LocalDate to) {
        return UseCaseOutput.body(200, incidentStore.incidentsOf(organizationId, personId, from, to)
                .stream().map(IncidentView::of).toList());
    }
}
