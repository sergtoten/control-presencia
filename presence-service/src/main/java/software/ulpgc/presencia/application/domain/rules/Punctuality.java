package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.model.ExpectedSlot;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

public class Punctuality {

    private static final Duration GRACE_PERIOD = Duration.ofMinutes(10);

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

    private static Duration retardationIn(Window window, Spans spans) {
        return spans.overlapping(window.start(), window.end()).stream()
                .findFirst()
                .filter(span -> span.in().isAfter(window.start().plus(GRACE_PERIOD)))
                .map(span -> Duration.between(window.start(), span.in()))
                .orElse(Duration.ZERO);
    }

    private static Duration earlyDepartureIn(Window window, Spans spans) {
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
