package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;
import java.util.regex.Pattern;

final class TextReader {

    private static final Pattern TEXT_FORMAT = Pattern.compile("[\\p{L}\\p{N}][\\p{L}\\p{N} .,&'()/-]*");

    private TextReader() {
    }

    static Optional<String> from(UseCase.Input input, String key, int maxLength) {
        return Optional.ofNullable(input.get(key))
                .map(String::trim)
                .filter(value -> value.length() <= maxLength && TEXT_FORMAT.matcher(value).matches());
    }
}
