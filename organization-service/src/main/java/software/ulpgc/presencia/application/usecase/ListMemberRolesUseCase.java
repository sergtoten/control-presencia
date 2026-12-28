package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;
import software.ulpgc.presencia.application.usecase.support.MemberRoleView;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;

import java.util.Optional;


public class ListMemberRolesUseCase implements UseCase {

    private final MembershipStore membershipStore;

    public ListMemberRolesUseCase(MembershipStore membershipStore) {
        this.membershipStore = membershipStore;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> organizationId = OrganizationIdReader.from(input);
        return validateAndListRoles(organizationId);
    }

    private Output validateAndListRoles(Optional<String> organizationId) {
        return RequiredInput.checkFields(RequiredInput.field("organization id", organizationId))
                .orElseGet(() -> listMembers(organizationId.get()));
    }

    private Output listMembers(String organizationId) {
        return UseCaseOutput.body(200, membershipStore.membersOf(organizationId).stream()
                .map(MemberRoleView::of)
                .toList());
    }
}
