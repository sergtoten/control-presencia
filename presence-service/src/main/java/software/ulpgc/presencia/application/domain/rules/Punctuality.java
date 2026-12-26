package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.model.ExpectedSlot;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

public class Punctuality {

    private static final Duration GRACE_PERIOD = Duration.ofMinutes(10);
    private static final Duration EXIT_MARGIN = Duration.ofHours(1);

    private record Window(Instant start, Instant end) {}

    private Punctuality() {
    }

    public static Duration retardation(Spans spans, List<ExpectedSlot> slots, LocalDate date, ZoneId zone) {
        return slots.stream()
                .map(slot -> retardationIn(windowOf(slot, date, zone), spans))
                .reduce(Duration.ZERO, Duration::plus);
    }

    public static Duration earlyDeparture(Spans spans, List<ExpectedSlot> slots, LocalDate date,
                                   Instant now, ZoneId zone) {
        return slots.stream()
                .map(slot -> windowOf(slot, date, zone))
                .filter(window -> now.isAfter(window.end()))
                .map(window -> earlyDepartureIn(window, spans))
                .reduce(Duration.ZERO, Duration::plus);
    }

    public static boolean afterLimit(List<ExpectedSlot> slots, LocalDate date, Instant now, ZoneId zone) {
        Instant firstStart = slots.stream()
                .map(slot -> windowOf(slot, date, zone).start())
                .min(Instant::compareTo)
                .orElseThrow();
        return now.isAfter(firstStart.plus(GRACE_PERIOD));
    }

    public static boolean missingExit(Spans spans, List<ExpectedSlot> slots, LocalDate date,
                                      Instant now, ZoneId zone) {
        return spans.values().stream()
                .filter(span -> span.out().isEmpty())
                .anyMatch(span -> isExitOverdue(span.in(), slots, date, now, zone));
    }

    private static boolean isExitOverdue(Instant in, List<ExpectedSlot> slots, LocalDate date,
                                         Instant now, ZoneId zone) {
        return slots.stream()
                .map(slot -> windowOf(slot, date, zone).end())
                .filter(end -> end.isAfter(in))
                .min(Instant::compareTo)
                .map(end -> now.isAfter(end.plus(EXIT_MARGIN)))
                .orElse(false);
    }

    // Arriving once the slot is over is being late for all of it, not leaving it early.
    private static boolean arrivedAfter(Window window, Spans spans) {
        return !spans.isEmpty() && spans.values().stream().noneMatch(span -> span.in().isBefore(window.end()));
    }

    private static Duration retardationIn(Window window, Spans spans) {
        if (arrivedAfter(window, spans)) return Duration.between(window.start(), window.end());
        return spans.overlapping(window.start(), window.end()).stream()
                .findFirst()
                .filter(span -> span.in().isAfter(window.start().plus(GRACE_PERIOD)))
                .map(span -> Duration.between(window.start(), span.in()))
                .orElse(Duration.ZERO);
    }

    private static Duration earlyDepartureIn(Window window, Spans spans) {
        if (arrivedAfter(window, spans)) return Duration.ZERO;
        List<Spans.Span> inWindow = spans.overlapping(window.start(), window.end());
        if (inWindow.isEmpty()) return Duration.between(window.start(), window.end());
        if (inWindow.stream().anyMatch(span -> span.out().isEmpty())) return Duration.ZERO;
        Instant lastOut = inWindow.getLast().out().orElseThrow();
        return lastOut.isBefore(window.end()) ? Duration.between(lastOut, window.end()) : Duration.ZERO;
    }

    private static Window windowOf(ExpectedSlot slot, LocalDate date, ZoneId zone) {
        LocalDate endDate = slot.endsNextDay() ? date.plusDays(1) : date;
        return new Window(
                date.atTime(slot.start()).atZone(zone).toInstant(),
                endDate.atTime(slot.end()).atZone(zone).toInstant());
    }
}
