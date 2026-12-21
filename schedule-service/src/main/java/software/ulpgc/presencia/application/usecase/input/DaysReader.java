package software.ulpgc.presencia.application.usecase.input;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import software.ulpgc.presencia.application.UseCase;

import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class DaysReader {

    static final String DAYS = "days";
    private static final Gson GSON = new Gson();

    public static Optional<Set<DayOfWeek>> from(UseCase.Input input) {
        String raw = input.get(DAYS);
        if (raw == null || raw.isBlank()) return Optional.of(Set.of());
        try {
            String[] names = GSON.fromJson(raw, String[].class);
            return names == null || names.length > 7 ? Optional.empty() : Optional.of(toDays(names));
        } catch (JsonParseException | IllegalArgumentException | NullPointerException e) {
            return Optional.empty();
        }
    }

    private static Set<DayOfWeek> toDays(String[] names) {
        return Arrays.stream(names).map(name -> DayOfWeek.valueOf(name.trim().toUpperCase())).collect(Collectors.toSet());
    }
}
