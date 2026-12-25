package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;

public final class EmployeeNumberReader {

    static final String EMPLOYEE_NUMBER = "employeeNumber";
    static final int MAX_LENGTH = 30;

    public static Optional<String> from(UseCase.Input input) {
        return TextReader.from(input, EMPLOYEE_NUMBER, MAX_LENGTH);
    }
}
