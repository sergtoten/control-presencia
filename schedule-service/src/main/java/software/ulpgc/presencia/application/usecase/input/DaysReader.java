package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.ports.Deserializer;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class DaysReader {

    static final String DAYS = "days";
    public static Optional<Set<DayOfWeek>> from(UseCase.Input input, Deserializer<List<String>> deserializer) {
        String raw = input.get(DAYS);
        if (raw == null || raw.isBlank()) return Optional.of(Set.of());
        try {
            List<String> names = deserializer.deserialize(raw);
            return names == null || names.size() > 7 ? Optional.empty() : Optional.of(toDays(names));
        } catch (IllegalArgumentException | NullPointerException e) {
            return Optional.empty();
        }
    }

    private static Set<DayOfWeek> toDays(List<String> names) {
        return names.stream().map(name -> DayOfWeek.valueOf(name.trim().toUpperCase())).collect(Collectors.toSet());
    }
}
