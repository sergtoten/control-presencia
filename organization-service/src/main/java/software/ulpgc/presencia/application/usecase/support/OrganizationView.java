package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.Membership;
import software.ulpgc.presencia.application.model.Organization;

public record OrganizationView(String organizationId, String name, String role) {

    public static OrganizationView of(Organization organization, Membership membership) {
        return new OrganizationView(organization.organizationId(), organization.name(), membership.role().name());
    }
}
