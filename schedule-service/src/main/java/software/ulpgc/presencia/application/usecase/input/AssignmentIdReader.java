package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;

public final class AssignmentIdReader {

    static final String KEY = "assignmentId";

    public static Optional<String> from(UseCase.Input input) {
        return UuidReader.from(input, KEY);
    }
}
