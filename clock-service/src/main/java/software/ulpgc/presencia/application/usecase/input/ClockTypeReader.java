package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.ClockType;

import java.util.Optional;

public final class ClockTypeReader {

    static final String TYPE = "type";

    public static Optional<ClockType> from(UseCase.Input input) {
        return EnumReader.from(input, TYPE, ClockType.class);
    }
}
