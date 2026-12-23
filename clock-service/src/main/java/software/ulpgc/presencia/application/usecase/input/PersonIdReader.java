package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;

public final class PersonIdReader {

    static final String PERSON_ID = "personId";

    public static Optional<String> from(UseCase.Input input) {
        return UuidReader.from(input, PERSON_ID);
    }
}
