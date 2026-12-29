package software.ulpgc.presencia.application.domain.rules.support;

import software.ulpgc.presencia.application.model.ExpectedSlot;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

public class Punctuality {

    static final Duration GRACE_PERIOD = Duration.ofMinutes(10);

    private Punctuality() {
    }

    public static Duration lateness(Spans spans, List<ExpectedSlot> slots, LocalDate date, ZoneId zone) {
        return slots.stream()
                .map(slot -> latenessIn(Window.of(slot, date, zone), spans))
                .reduce(Duration.ZERO, Duration::plus);
    }

    public static Duration earlyDeparture(Spans spans, List<ExpectedSlot> slots, LocalDate date,
                                          Instant now, ZoneId zone) {
        return slots.stream()
                .map(slot -> Window.of(slot, date, zone))
                .filter(window -> now.isAfter(window.end()))
                .map(window -> earlyDepartureIn(window, spans))
                .reduce(Duration.ZERO, Duration::plus);
    }

    private static Duration latenessIn(Window window, Spans spans) {
        if (arrivedAfter(window, spans)) return window.length();
        return spans.overlapping(window.start(), window.end()).stream()
                .findFirst()
                .filter(span -> span.in().isAfter(window.start().plus(GRACE_PERIOD)))
                .map(span -> Duration.between(window.start(), span.in()))
                .orElse(Duration.ZERO);
    }

    private static Duration earlyDepartureIn(Window window, Spans spans) {
        if (arrivedAfter(window, spans)) return Duration.ZERO;
        List<Spans.Span> inWindow = spans.overlapping(window.start(), window.end());
        return inWindow.isEmpty() ? window.length() : timeLeftBeforeEnd(window, inWindow);
    }

    private static boolean arrivedAfter(Window window, Spans spans) {
        return !spans.isEmpty() && spans.values().stream().noneMatch(span -> span.in().isBefore(window.end()));
    }

    private static Duration timeLeftBeforeEnd(Window window, List<Spans.Span> inWindow) {
        if (inWindow.stream().anyMatch(span -> span.out().isEmpty())) return Duration.ZERO;
        Instant lastOut = inWindow.getLast().out().orElseThrow();
        return lastOut.isBefore(window.end()) ? Duration.between(lastOut, window.end()) : Duration.ZERO;
    }
}
