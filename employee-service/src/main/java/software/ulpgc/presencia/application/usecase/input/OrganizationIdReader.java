package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;

public final class OrganizationIdReader {

    static final String ORGANIZATION_ID = "organizationId";

    public static Optional<String> from(UseCase.Input input) {
        return UuidReader.from(input, ORGANIZATION_ID);
    }
}
