package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;

public final class WorkplaceReader {

    static final String WORKPLACE = "workplace";
    static final int MAX_LENGTH = 100;

    public static Optional<String> from(UseCase.Input input) {
        return TextReader.from(input, WORKPLACE, MAX_LENGTH);
    }
}
