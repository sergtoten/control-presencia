package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.PresenceAccessRules;
import software.ulpgc.presencia.application.model.Incident;
import software.ulpgc.presencia.application.model.IncidentType;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.IncidentStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.RegisterIncidentForm;
import software.ulpgc.presencia.application.usecase.support.IncidentEvents;
import software.ulpgc.presencia.application.usecase.support.IncidentView;
import software.ulpgc.presencia.application.usecase.support.PresenceViolationOutput;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

public class RegisterIncidentUseCase implements UseCase {
    private final Clock clock;
    private final ZoneId zone;
    private final MembershipDirectory directory;
    private final IncidentStore incidentStore;
    private final EventPublisher publisher;

    public RegisterIncidentUseCase(Clock clock, ZoneId zone, MembershipDirectory directory,
                                   IncidentStore incidentStore, EventPublisher publisher) {
        this.clock = clock;
        this.zone = zone;
        this.directory = directory;
        this.incidentStore = incidentStore;
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        RegisterIncidentForm form = RegisterIncidentForm.from(input);
        return validateAndRegister(callerId, form);
    }

    private Output validateAndRegister(Optional<String> callerId, RegisterIncidentForm form) {
        return RequiredInput.check(callerId, form.fields())
                .orElseGet(() -> PresenceViolationOutput.guard(() -> register(callerId.get(),
                        form.organizationId().get(), form.personId().get(), form.date().get(),
                        form.type().get(), form.description().get())));
    }

    private Output register(String callerId, String organizationId, String personId,
                            LocalDate date, IncidentType type, String description) {
        Instant now = clock.now();
        validateRegistration(callerId, organizationId, personId, date, now);
        return saveAndRespond(
                Incident.create(personId, organizationId, date, type, description, callerId, now));
    }

    private void validateRegistration(String callerId, String organizationId, String personId,
                                  LocalDate date, Instant now) {
        PresenceAccessRules.validateRegister(
                directory.roleOf(callerId, organizationId),
                directory.roleOf(personId, organizationId),
                date, LocalDate.ofInstant(now, zone));
    }

    private Output saveAndRespond(Incident incident) {
        incidentStore.save(incident);
        publisher.publish(IncidentEvents.registered(incident));
        return UseCaseOutput.body(201, IncidentView.of(incident));
    }
}
