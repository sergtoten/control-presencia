package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.Organization;

public record CreatedOrganizationView(String organizationId) {

    public static CreatedOrganizationView of(Organization organization) {
        return new CreatedOrganizationView(organization.organizationId());
    }
}
