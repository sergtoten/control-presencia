package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;

import java.time.LocalDate;
import java.util.Optional;

public record PersonPeriodForm(
        Optional<String> organizationId,
        Optional<String> personId,
        Optional<LocalDate> from,
        Optional<LocalDate> to
) {

    public static PersonPeriodForm from(UseCase.Input input) {
        return new PersonPeriodForm(
                OrganizationIdReader.from(input),
                PersonIdReader.from(input),
                DateReader.fromDate(input),
                DateReader.toDate(input));
    }

    public RequiredInput.Field[] fields() {
        return new RequiredInput.Field[]{
                RequiredInput.field("organizationId", organizationId),
                RequiredInput.field("personId", personId),
                RequiredInput.field("from", from),
                RequiredInput.field("to", to)
        };
    }
}
