package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.domain.rules.MembershipRules;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.usecase.support.MemberView;
import software.ulpgc.presencia.application.usecase.support.MembershipViolationOutput;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;

import java.util.List;
import java.util.Optional;


public class ListMembersUseCase implements UseCase {

    private final MembershipStore membershipStore;

    public ListMembersUseCase(MembershipStore membershipStore) {
        this.membershipStore = membershipStore;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        Optional<String> organizationId = OrganizationIdReader.from(input);
        return validateAndListMembers(callerId, organizationId);
    }

    private Output validateAndListMembers(Optional<String> callerId, Optional<String> organizationId) {
        return RequiredInput.check(callerId, RequiredInput.field("organization id", organizationId))
                .orElseGet(() -> MembershipViolationOutput.guard(() ->
                        listMembers(callerId.get(), organizationId.get())));
    }

    private Output listMembers(String callerId, String organizationId) {
        List<Membership> memberships = membershipStore.membersOf(organizationId);
        new MembershipRules(memberships).validateList(callerId);
        return UseCaseOutput.body(200, memberships.stream().map(MemberView::of).toList());
    }
}
