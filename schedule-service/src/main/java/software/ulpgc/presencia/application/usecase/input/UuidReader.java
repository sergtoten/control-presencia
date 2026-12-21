package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;
import java.util.regex.Pattern;

final class UuidReader {

    private static final Pattern UUID_FORMAT = Pattern.compile("[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}");

    private UuidReader() {
    }

    static Optional<String> from(UseCase.Input input, String key) {
        String value = normalize(input.get(key));
        return value != null && UUID_FORMAT.matcher(value).matches()
                ? Optional.of(value)
                : Optional.empty();
    }

    private static String normalize(String raw) {
        return raw == null ? null : raw.trim();
    }
}
