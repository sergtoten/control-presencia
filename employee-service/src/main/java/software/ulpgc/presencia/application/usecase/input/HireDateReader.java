package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public final class HireDateReader {

    static final String HIRE_DATE = "hireDate";

    public static Optional<LocalDate> from(UseCase.Input input) {
        String value = input.get(HIRE_DATE);
        if (value == null) return Optional.empty();
        try {
            return Optional.of(LocalDate.parse(value.trim()));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }
}
