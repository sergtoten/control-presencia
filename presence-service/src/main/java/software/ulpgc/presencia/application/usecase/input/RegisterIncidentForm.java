package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.IncidentType;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;

import java.time.LocalDate;
import java.util.Optional;

public record RegisterIncidentForm(
        Optional<String> organizationId,
        Optional<String> personId,
        Optional<LocalDate> date,
        Optional<IncidentType> type,
        Optional<String> description
) {

    public static RegisterIncidentForm from(UseCase.Input input) {
        return new RegisterIncidentForm(
                OrganizationIdReader.from(input),
                PersonIdReader.from(input),
                DateReader.from(input),
                IncidentTypeReader.from(input),
                DescriptionReader.from(input));
    }

    public RequiredInput.Field[] fields() {
        return new RequiredInput.Field[]{
                RequiredInput.field("organizationId", organizationId),
                RequiredInput.field("personId", personId),
                RequiredInput.field("date", date),
                RequiredInput.field("type", type),
                RequiredInput.field("description", description)
        };
    }
}
