package software.ulpgc.presencia.application;

import java.util.Optional;
import java.util.regex.Pattern;

/** The code and the QR carry the same thing: six digits. */
public final class ClockCodes {

    private static final Pattern FORMAT = Pattern.compile("[0-9]{6}");

    private ClockCodes() {
    }

    public static Optional<String> parse(String raw) {
        return Optional.ofNullable(raw)
                .map(value -> value.replace(" ", ""))
                .filter(value -> FORMAT.matcher(value).matches());
    }
}
