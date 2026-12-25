package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;

public final class CallerIdReader {

    static final String CALLER_ID = "callerId";

    public static Optional<String> from(UseCase.Input input) {
        return UuidReader.from(input, CALLER_ID);
    }
}
