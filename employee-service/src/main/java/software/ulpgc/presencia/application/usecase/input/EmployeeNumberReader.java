package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;

public final class EmployeeNumberReader {

    static final String EMPLOYEE_NUMBER = "employeeNumber";
    static final int MAX_LENGTH = 30;

    public static Optional<Optional<String>> optionalFrom(UseCase.Input input) {
        String raw = input.get(EMPLOYEE_NUMBER);
        if (raw == null || raw.isBlank()) return Optional.of(Optional.empty());
        return TextReader.from(input, EMPLOYEE_NUMBER, MAX_LENGTH).map(Optional::of);
    }
}
