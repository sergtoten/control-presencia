package software.ulpgc.presencia.application.domain.rules;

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

/**
 * The work day an entry belongs to. A slot can be on the other side of midnight: a night shift entered after 00:00
 * belongs to the day it started, and a slot starting at 00:00 entered at 23:55 belongs to the next day.
 */
class EntryDay {

    private static final Duration EARLY_MARGIN = Duration.ofHours(1);

    private EntryDay() {
    }

    static LocalDate of(Instant in, Map<LocalDate, List<ExpectedSlot>> slotsByDay, ZoneId zone) {
        LocalDate today = in.atZone(zone).toLocalDate();
        List<LocalDate> days = List.of(today, today.minusDays(1), today.plusDays(1));
        return dayWithSlot(days, slotsByDay, zone, window -> isDuring(in, window))
                .or(() -> dayWithSlot(days, slotsByDay, zone, window -> isShortlyBefore(in, window)))
                .orElse(today);
    }

    private static Optional<LocalDate> dayWithSlot(List<LocalDate> days, Map<LocalDate, List<ExpectedSlot>> slotsByDay,
                                                   ZoneId zone, Predicate<Punctuality.Window> matches) {
        return days.stream()
                .filter(day -> windowsOf(day, slotsByDay, zone).anyMatch(matches))
                .findFirst();
    }

    private static Stream<Punctuality.Window> windowsOf(LocalDate day, Map<LocalDate, List<ExpectedSlot>> slotsByDay,
                                                        ZoneId zone) {
        return slotsByDay.getOrDefault(day, List.of()).stream()
                .map(slot -> Punctuality.windowOf(slot, day, zone));
    }

    private static boolean isDuring(Instant in, Punctuality.Window window) {
        return !in.isBefore(window.start()) && in.isBefore(window.end());
    }

    private static boolean isShortlyBefore(Instant in, Punctuality.Window window) {
        return in.isBefore(window.start()) && !in.isBefore(window.start().minus(EARLY_MARGIN));
    }
}
