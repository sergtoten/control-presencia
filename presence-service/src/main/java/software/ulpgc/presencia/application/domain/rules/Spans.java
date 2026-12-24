package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.Punch;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

record Spans(List<Span> values) {

    Spans {
        values = List.copyOf(values);
    }

    record Span(Instant in, Optional<Instant> out) {}

    public static Spans of(List<Punch> punches, LocalDate date, ZoneId zone) {
        List<Punch> sorted = orderedPunches(punches);
        List<Span> spans = IntStream.range(0, sorted.size())
                .filter(i -> isEntryOn(sorted.get(i), date, zone))
                .mapToObj(i -> new Span(sorted.get(i).occurredAt(), outAfter(sorted, i)))
                .toList();
        return new Spans(spans);
    }

    public boolean isEmpty() {
        return values.isEmpty();
    }

    public boolean hasOpen() {
        return values.stream().anyMatch(span -> span.out().isEmpty());
    }

    public Duration worked() {
        return values.stream()
                .filter(span -> span.out().isPresent())
                .map(span -> Duration.between(span.in(), span.out().get()))
                .reduce(Duration.ZERO, Duration::plus);
    }

    List<Span> overlapping(Instant start, Instant end) {
        return values.stream()
                .filter(span -> span.in().isBefore(end))
                .filter(span -> span.out().map(out -> out.isAfter(start)).orElse(true))
                .toList();
    }

    private static boolean isEntryOn(Punch punch, LocalDate date, ZoneId zone) {
        return punch.type() == ClockType.IN && isLocalDate(punch, date, zone);
    }
    private static Optional<Instant> outAfter(List<Punch> punches, int i) {
        if (i + 1 == punches.size() || punches.get(i + 1).type() != ClockType.OUT) return Optional.empty();
        return Optional.of(punches.get(i + 1).occurredAt());
    }

    private static boolean isLocalDate(Punch punch, LocalDate date, ZoneId zone) {
        return punch.occurredAt().atZone(zone).toLocalDate().equals(date);
    }

    private static List<Punch> orderedPunches(List<Punch> punches) {
        return punches.stream().sorted(Comparator.comparing(Punch::occurredAt)).toList();
    }

}
