package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

public final class DniReader {

    static final String DNI = "dni";
    private static final int LENGTH = 9;
    private static final Pattern DNI_FORMAT = Pattern.compile("\\d{8}[A-Z]", Pattern.CASE_INSENSITIVE);
    private static final String CONTROL_LETTERS = "TRWAGMYFPDXBNJZSQVHLCKE";

    public static Optional<String> from(UseCase.Input input) {
        return TextReader.from(input, DNI, LENGTH, DNI_FORMAT)
                .map(dni -> dni.toUpperCase(Locale.ROOT))
                .filter(DniReader::hasValidControlLetter);
    }

    private static boolean hasValidControlLetter(String dni) {
        int number = Integer.parseInt(dni.substring(0, 8));
        return dni.charAt(8) == CONTROL_LETTERS.charAt(number % 23);
    }
}
