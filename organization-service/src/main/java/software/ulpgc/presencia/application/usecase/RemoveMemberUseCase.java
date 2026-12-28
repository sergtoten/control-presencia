package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.domain.rules.MembershipRules;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.usecase.support.EmptyView;
import software.ulpgc.presencia.application.usecase.support.MembershipLookup;
import software.ulpgc.presencia.application.usecase.support.MembershipViolationOutput;
import software.ulpgc.presencia.application.usecase.support.OrganizationEvents;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.MemberIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;

import java.util.List;
import java.util.Optional;


public class RemoveMemberUseCase implements UseCase {

    private final Clock clock;
    private final MembershipStore membershipStore;
    private final EventPublisher publisher;

    public RemoveMemberUseCase(Clock clock, MembershipStore membershipStore, EventPublisher publisher) {
        this.clock = clock;
        this.membershipStore = membershipStore;
        this.publisher = publisher;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> memberId = MemberIdReader.from(input);
        return validateAndRemove(callerId, organizationId, memberId);
    }

    private Output validateAndRemove(Optional<String> callerId, Optional<String> organizationId,
            Optional<String> memberId) {
        return RequiredInput.check(callerId,
                        RequiredInput.field("organization id", organizationId),
                        RequiredInput.field("member id", memberId))
                .orElseGet(() -> MembershipViolationOutput.guard(() ->
                        removeMember(callerId.get(), organizationId.get(), memberId.get())));
    }

    private Output removeMember(String callerId, String organizationId, String memberId) {
        List<Membership> memberships = membershipStore.membersOf(organizationId);
        Membership member = MembershipLookup.memberOrUnknown(memberships, memberId, organizationId, clock.now());
        new MembershipRules(memberships).validateRemove(callerId, member);
        return deleteAndRespond(callerId, member);
    }

    private Output deleteAndRespond(String callerId, Membership member) {
        membershipStore.delete(member.personId(), member.organizationId());
        publisher.publish(OrganizationEvents.memberRemoved(clock.now(), callerId, member));
        return UseCaseOutput.body(200, new EmptyView());
    }
}
