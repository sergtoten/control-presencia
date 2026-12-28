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
import software.ulpgc.presencia.application.usecase.input.DateReader;
import software.ulpgc.presencia.application.usecase.input.DescriptionReader;
import software.ulpgc.presencia.application.usecase.input.IncidentTypeReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.PersonIdReader;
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
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> personId = PersonIdReader.from(input);
        Optional<LocalDate> date = DateReader.from(input);
        Optional<IncidentType> type = IncidentTypeReader.from(input);
        Optional<String> description = DescriptionReader.from(input);
        return validateAndRegister(callerId, organizationId, personId, date, type, description);
    }

    private Output validateAndRegister(Optional<String> callerId, Optional<String> organizationId,
            Optional<String> personId, Optional<LocalDate> date, Optional<IncidentType> type,
            Optional<String> description) {
        return RequiredInput.check(callerId,
                        RequiredInput.field("organizationId", organizationId),
                        RequiredInput.field("personId", personId),
                        RequiredInput.field("date", date),
                        RequiredInput.field("type", type),
                        RequiredInput.field("description", description))
                .orElseGet(() -> PresenceViolationOutput.guard(() ->
                        register(callerId.get(), organizationId.get(), personId.get(),
                                date.get(), type.get(), description.get())));
    }

    private Output register(String callerId, String organizationId, String personId,
                            LocalDate date, IncidentType type, String description) {
        Instant now = clock.now();
        PresenceAccessRules.validateRegister(
                directory.roleOf(callerId, organizationId),
                directory.roleOf(personId, organizationId),
                date, LocalDate.ofInstant(now, zone));
        return saveAndRespond(personId, organizationId, date, type, description, callerId, now);
    }

    private Output saveAndRespond(String personId, String organizationId, LocalDate date, IncidentType type,
                                  String description, String callerId, Instant now) {
        Incident incident = Incident.create(personId, organizationId, date, type, description, callerId, now);
        incidentStore.save(incident);
        publisher.publish(IncidentEvents.registered(incident));
        return UseCaseOutput.body(201, IncidentView.of(incident));
    }
}
