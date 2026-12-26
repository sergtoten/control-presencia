package software.ulpgc.presencia.application.domain.rules;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Numbers given by the system are E-001, E-002... per organization; numbers typed by hand do not count. */
public final class EmployeeNumbering {

    private static final Pattern GENERATED = Pattern.compile("E-(\\d{1,9})");

    private EmployeeNumbering() {
    }

    public static String next(List<String> taken) {
        int last = taken.stream()
                .map(GENERATED::matcher)
                .filter(Matcher::matches)
                .mapToInt(matcher -> Integer.parseInt(matcher.group(1)))
                .max()
                .orElse(0);
        return "E-%03d".formatted(last + 1);
    }
}
