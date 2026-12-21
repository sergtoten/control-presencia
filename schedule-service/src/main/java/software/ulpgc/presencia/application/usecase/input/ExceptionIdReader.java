package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;

public final class ExceptionIdReader {

    static final String KEY = "exceptionId";

    public static Optional<String> from(UseCase.Input input) {
        return UuidReader.from(input, KEY);
    }
}
