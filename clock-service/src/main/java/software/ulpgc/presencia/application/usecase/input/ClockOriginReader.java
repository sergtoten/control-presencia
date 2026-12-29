package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.ClockOrigin;

import java.util.Optional;

public final class ClockOriginReader {

    static final String ORIGIN = "origin";

    public static Optional<ClockOrigin> from(UseCase.Input input) {
        return EnumReader.from(input, ORIGIN, ClockOrigin.class);
    }
}
