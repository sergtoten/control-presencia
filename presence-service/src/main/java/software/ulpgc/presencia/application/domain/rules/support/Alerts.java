package software.ulpgc.presencia.application.domain.rules.support;

import software.ulpgc.presencia.application.model.ExpectedSlot;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

public class Alerts {

    private static final Duration EXIT_MARGIN = Duration.ofHours(1);

    private Alerts() {
    }

    public static boolean isAbsenceDue(List<ExpectedSlot> slots, LocalDate date, Instant now, ZoneId zone) {
        Instant firstStart = slots.stream()
                .map(slot -> Window.of(slot, date, zone).start())
                .min(Instant::compareTo)
                .orElseThrow();
        return now.isAfter(firstStart.plus(Punctuality.GRACE_PERIOD));
    }

    public static boolean missingExit(Spans spans, List<ExpectedSlot> slots, LocalDate date, Instant now, ZoneId zone) {
        return spans.values().stream()
                .filter(span -> span.out().isEmpty())
                .anyMatch(span -> isExitOverdue(span.in(), slots, date, now, zone));
    }

    private static boolean isExitOverdue(Instant in, List<ExpectedSlot> slots, LocalDate date,
                                         Instant now, ZoneId zone) {
        return slots.stream()
                .map(slot -> Window.of(slot, date, zone).end())
                .filter(end -> end.isAfter(in))
                .min(Instant::compareTo)
                .map(end -> now.isAfter(end.plus(EXIT_MARGIN)))
                .orElse(false);
    }
}
