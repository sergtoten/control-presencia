package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;
import java.util.regex.Pattern;

public final class CodeReader {

    static final String CODE = "code";
    private static final Pattern CODE_FORMAT = Pattern.compile("[0-9]{6}");

    public static Optional<String> from(UseCase.Input input) {
        return Optional.ofNullable(input.get(CODE))
                .map(String::trim)
                .filter(code -> CODE_FORMAT.matcher(code).matches());
    }
}
