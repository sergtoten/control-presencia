package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;
import java.util.regex.Pattern;

final class TextReader {

    private TextReader() {
    }

    static Optional<String> from(UseCase.Input input, String key, int maxLength, Pattern format) {
        return Optional.ofNullable(input.get(key))
                .map(String::trim)
                .filter(value -> value.length() <= maxLength && format.matcher(value).matches());
    }
}
