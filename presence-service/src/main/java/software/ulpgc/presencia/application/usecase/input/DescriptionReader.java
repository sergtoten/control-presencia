package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;

public final class DescriptionReader {

    static final String DESCRIPTION = "description";
    private static final int MAX_LENGTH = 500;

    public static Optional<String> from(UseCase.Input input) {
        return Optional.ofNullable(input.get(DESCRIPTION))
                .map(String::trim)
                .filter(description -> !description.isEmpty() && description.length() <= MAX_LENGTH);
    }
}
