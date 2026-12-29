package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;
import java.util.regex.Pattern;

public final class NameReader {

    static final String NAME = "name";
    static final int MAX_LENGTH = 100;
    private static final Pattern NAME_FORMAT = Pattern.compile("\\p{L}[\\p{L} .'-]*");

    public static Optional<String> from(UseCase.Input input) {
        return TextReader.from(input, NAME, MAX_LENGTH, NAME_FORMAT);
    }
}
