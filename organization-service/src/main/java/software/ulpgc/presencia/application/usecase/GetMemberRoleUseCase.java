package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.usecase.support.MemberRoleView;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.usecase.input.MemberIdReader;
import software.ulpgc.presencia.application.usecase.input.OrganizationIdReader;

import java.util.Optional;


public class GetMemberRoleUseCase implements UseCase {

    private final MembershipStore membershipStore;

    public GetMemberRoleUseCase(MembershipStore membershipStore) {
        this.membershipStore = membershipStore;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> organizationId = OrganizationIdReader.from(input);
        Optional<String> memberId = MemberIdReader.from(input);
        return validateAndFindRole(organizationId, memberId);
    }

    private Output validateAndFindRole(Optional<String> organizationId, Optional<String> memberId) {
        return RequiredInput.checkFields(
                        RequiredInput.field("organization id", organizationId),
                        RequiredInput.field("member id", memberId))
                .orElseGet(() -> findAndRespond(memberId.get(), organizationId.get()));
    }

    private Output findAndRespond(String memberId, String organizationId) {
        return membershipStore.find(memberId, organizationId)
                .map(membership -> UseCaseOutput.body(200, MemberRoleView.of(membership)))
                .orElseGet(() -> UseCaseOutput.error(404, "Not a member"));
    }
}
