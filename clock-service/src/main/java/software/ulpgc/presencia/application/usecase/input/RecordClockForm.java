package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.ClockOrigin;
import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;

import java.util.Optional;

public record RecordClockForm(
        Optional<String> organizationId,
        Optional<String> code,
        Optional<ClockType> type,
        Optional<ClockOrigin> origin
) {

    public static RecordClockForm from(UseCase.Input input) {
        return new RecordClockForm(
                OrganizationIdReader.from(input),
                CodeReader.from(input),
                ClockTypeReader.from(input),
                ClockOriginReader.from(input));
    }

    public RequiredInput.Field[] fields() {
        return new RequiredInput.Field[]{
                RequiredInput.field("organizationId", organizationId),
                RequiredInput.field("code", code),
                RequiredInput.field("type", type),
                RequiredInput.field("origin", origin)
        };
    }
}
