package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.domain.rules.MembershipRules;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.usecase.support.MemberRoleView;
import software.ulpgc.presencia.application.usecase.support.MembershipViolationOutput;
import software.ulpgc.presencia.application.usecase.support.OrganizationEvents;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.ports.persistence.UserDirectory;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.DniReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.RoleReader;

import java.util.Optional;


public class AddMemberUseCase implements UseCase {

    private final Clock clock;
    private final MembershipStore membershipStore;
    private final UserDirectory userDirectory;
    private final EventPublisher publisher;

    public AddMemberUseCase(Clock clock, MembershipStore membershipStore, UserDirectory userDirectory, EventPublisher publisher) {
        this.clock = clock;
        this.membershipStore = membershipStore;
        this.userDirectory = userDirectory;
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> dni = DniReader.from(input);
        Optional<Role> role = RoleReader.from(input);
        return validateAndAdd(callerId, organizationId, dni, role);
    }

    private Output validateAndAdd(Optional<String> callerId, Optional<String> organizationId, Optional<String> dni,
            Optional<Role> role) {
        return RequiredInput.check(callerId,
                        RequiredInput.field("organization id", organizationId),
                        RequiredInput.field("dni", dni),
                        RequiredInput.field("role", role))
                .orElseGet(() -> MembershipViolationOutput.guard(() ->
                        addMember(callerId.get(), organizationId.get(), dni.get(), role.get())));
    }

    private Output addMember(String callerId, String organizationId, String dni, Role role) {
        MembershipRules rules = new MembershipRules(membershipStore.membersOf(organizationId));
        rules.validateAdmin(callerId);
        return userDirectory.personIdOf(dni)
                .map(personId -> addPerson(rules, callerId,
                        Membership.create(personId, organizationId, role, clock.now())))
                .orElseGet(() -> UseCaseOutput.error(404, "person not found"));
    }

    private Output addPerson(MembershipRules rules, String callerId, Membership newMember) {
        rules.validateAdd(callerId, newMember);
        return saveAndRespond(callerId, newMember);
    }

    private Output saveAndRespond(String callerId, Membership newMember) {
        membershipStore.save(newMember);
        publisher.publish(OrganizationEvents.memberAdded(callerId, newMember));
        return UseCaseOutput.body(201, MemberRoleView.of(newMember));
    }
}
