package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.usecase.support.OrganizationView;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;
import software.ulpgc.presencia.application.usecase.support.UseCaseOutput;
import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.ports.persistence.OrganizationStore;
import software.ulpgc.presencia.application.usecase.input.CallerIdReader;

import java.util.List;
import java.util.Optional;

public class ListMyOrganizationsUseCase implements UseCase {

    private final MembershipStore membershipStore;
    private final OrganizationStore organizationStore;

    public ListMyOrganizationsUseCase(MembershipStore membershipStore, OrganizationStore organizationStore) {
        this.membershipStore = membershipStore;
        this.organizationStore = organizationStore;
    }

    @Override
    public Output execute(Input input) {
        Optional<String> callerId = CallerIdReader.from(input);
        return validateAndListOrganizations(callerId);
    }

    private Output validateAndListOrganizations(Optional<String> callerId) {
        return RequiredInput.check(callerId)
                .orElseGet(() -> UseCaseOutput.body(200, viewsOf(membershipStore.membershipsOf(callerId.get()))));
    }

    private List<OrganizationView> viewsOf(List<Membership> memberships) {
        return memberships.stream()
                .flatMap(membership -> organizationStore.findById(membership.organizationId())
                        .map(organization -> OrganizationView.of(organization, membership))
                        .stream())
                .toList();
    }
}
