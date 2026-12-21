package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public final class DateReader {

    static final String DATE = "date";

    public static Optional<LocalDate> from(UseCase.Input input) {
        return parse(input.get(DATE));
    }

    static Optional<LocalDate> parse(String raw) {
        if (raw == null) return Optional.empty();
        try {
            return Optional.of(LocalDate.parse(raw.trim()));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }
}
