package software.ulpgc.presencia.application.domain.rules.support;

import software.ulpgc.presencia.application.model.ExpectedSlot;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class EntryDay {

    private static final Duration EARLY_MARGIN = Duration.ofHours(1);

    private EntryDay() {
    }

    public static LocalDate of(Instant in, Map<LocalDate, List<ExpectedSlot>> slotsByDay, ZoneId zone) {
        LocalDate today = in.atZone(zone).toLocalDate();
        List<LocalDate> days = List.of(today, today.minusDays(1), today.plusDays(1));
        return dayWithSlot(days, slotsByDay, zone, window -> window.contains(in))
                .or(() -> dayWithSlot(days, slotsByDay, zone, window -> isShortlyBefore(in, window)))
                .orElse(today);
    }

    private static Optional<LocalDate> dayWithSlot(List<LocalDate> days, Map<LocalDate, List<ExpectedSlot>> slotsByDay,
                                                   ZoneId zone, Predicate<Window> matches) {
        return days.stream()
                .filter(day -> windowsOf(day, slotsByDay, zone).anyMatch(matches))
                .findFirst();
    }

    private static Stream<Window> windowsOf(LocalDate day, Map<LocalDate, List<ExpectedSlot>> slotsByDay,
                                              ZoneId zone) {
        return slotsByDay.getOrDefault(day, List.of()).stream()
                .map(slot -> Window.of(slot, day, zone));
    }

    private static boolean isShortlyBefore(Instant in, Window window) {
        return in.isBefore(window.start()) && !in.isBefore(window.start().minus(EARLY_MARGIN));
    }
}
