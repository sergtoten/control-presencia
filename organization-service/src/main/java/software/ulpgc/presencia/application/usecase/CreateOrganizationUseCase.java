package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.usecase.support.CreatedOrganizationView;
import software.ulpgc.presencia.application.usecase.support.OrganizationEvents;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.ports.persistence.OrganizationStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationNameReader;

import java.util.Optional;

public class CreateOrganizationUseCase implements UseCase {
    private final Clock clock;
    private final OrganizationStore organizationStore;
    private final MembershipStore membershipStore;
    private final EventPublisher publisher;

    public CreateOrganizationUseCase(Clock clock, OrganizationStore organizationStore,
                                     MembershipStore membershipStore, EventPublisher publisher) {
        this.clock = clock;
        this.organizationStore = organizationStore;
        this.membershipStore = membershipStore;
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> name = OrganizationNameReader.from(input);
        return validateAndCreate(callerId, name);
    }

    private Output validateAndCreate(Optional<String> callerId, Optional<String> name) {
        return RequiredInput.check(callerId, RequiredInput.field("name", name))
                .orElseGet(() -> saveAndRespond(Organization.create(name.get(), callerId.get(), clock.now())));
    }

    private Output saveAndRespond(Organization organization) {
        if (!organizationStore.save(organization)) return UseCaseOutput.error(409, "an organization with this name already exists");
        membershipStore.save(Membership.create(organization.createdBy(), organization.organizationId(), Role.ADMIN, organization.createdAt()));
        publisher.publish(OrganizationEvents.created(organization));
        return UseCaseOutput.body(201, CreatedOrganizationView.of(organization));
    }
}
