package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;

public final class PositionReader {

    static final String POSITION = "position";
    static final int MAX_LENGTH = 100;

    public static Optional<String> from(UseCase.Input input) {
        return TextReader.from(input, POSITION, MAX_LENGTH);
    }
}
