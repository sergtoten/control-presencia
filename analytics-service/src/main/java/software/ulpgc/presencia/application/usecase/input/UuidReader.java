package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;
import java.util.regex.Pattern;

public final class UuidReader {

    private static final Pattern UUID_FORMAT = Pattern.compile("[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}");

    private UuidReader() {
    }

    public static Optional<String> from(UseCase.Input input, String key) {
        return Optional.ofNullable(input.get(key))
                .map(String::trim)
                .filter(value -> UUID_FORMAT.matcher(value).matches());
    }
}
