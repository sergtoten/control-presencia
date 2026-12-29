package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.domain.rules.MembershipRules;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.usecase.support.MemberRoleView;
import software.ulpgc.presencia.application.usecase.support.MembershipLookup;
import software.ulpgc.presencia.application.usecase.support.MembershipViolationOutput;
import software.ulpgc.presencia.application.usecase.support.OrganizationEvents;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.MemberIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.input.RoleReader;

import java.util.List;
import java.util.Optional;


public class ChangeMemberRoleUseCase implements UseCase {

    private final Clock clock;
    private final MembershipStore membershipStore;
    private final EventPublisher publisher;

    public ChangeMemberRoleUseCase(Clock clock, MembershipStore membershipStore, EventPublisher publisher) {
        this.clock = clock;
        this.membershipStore = membershipStore;
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> memberId = MemberIdReader.from(input);
        Optional<Role> newRole = RoleReader.from(input);
        return validateAndChangeRole(callerId, organizationId, memberId, newRole);
    }

    private Output validateAndChangeRole(Optional<String> callerId, Optional<String> organizationId,
            Optional<String> memberId, Optional<Role> newRole) {
        return RequiredInput.check(callerId,
                        RequiredInput.field("organization id", organizationId),
                        RequiredInput.field("member id", memberId),
                        RequiredInput.field("role", newRole))
                .orElseGet(() -> MembershipViolationOutput.guard(() ->
                        changeRole(callerId.get(), organizationId.get(), memberId.get(), newRole.get())));
    }

    private Output changeRole(String callerId, String organizationId, String memberId, Role newRole) {
        List<Membership> memberships = membershipStore.membersOf(organizationId);
        Membership member = MembershipLookup.memberOrUnknown(memberships, memberId, organizationId, clock.now());
        new MembershipRules(memberships).validateChangeRole(callerId, member, newRole);
        return applyRole(callerId, member, newRole);
    }

    private Output applyRole(String callerId, Membership member, Role newRole) {
        if (member.role() == newRole) return UseCaseOutput.body(200, MemberRoleView.of(member));
        return saveAndRespond(callerId, member, newRole);
    }

    private Output saveAndRespond(String callerId, Membership member, Role newRole) {
        Membership changed = member.changeRole(newRole);
        membershipStore.save(changed);
        publisher.publish(OrganizationEvents.roleChanged(clock.now(), callerId, member, newRole));
        return UseCaseOutput.body(200, MemberRoleView.of(changed));
    }
}
