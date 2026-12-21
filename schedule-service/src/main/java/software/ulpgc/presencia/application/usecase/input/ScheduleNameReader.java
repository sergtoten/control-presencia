package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;
import java.util.regex.Pattern;

public final class ScheduleNameReader {

    static final String NAME = "name";
    static final int MAX_LENGTH = 100;
    private static final Pattern NAME_FORMAT = Pattern.compile("[\\p{L}\\p{N}][\\p{L}\\p{N} .,&'-]*");

    public static Optional<String> from(UseCase.Input input) {
        String name = normalize(input.get(NAME));
        return name != null && name.length() <= MAX_LENGTH && NAME_FORMAT.matcher(name).matches()
                ? Optional.of(name)
                : Optional.empty();
    }

    private static String normalize(String raw) {
        return raw == null ? null : raw.trim();
    }
}
