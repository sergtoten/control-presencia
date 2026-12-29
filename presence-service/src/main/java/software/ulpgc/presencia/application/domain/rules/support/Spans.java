package software.ulpgc.presencia.application.domain.rules.support;

import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.Punch;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.IntStream;

public record Spans(List<Span> values) {

    public Spans {
        values = List.copyOf(values);
    }

    record Span(Instant in, Optional<Instant> out) {}

    public static Spans of(List<Punch> punches, Predicate<Instant> isEntryOfTheDay) {
        List<Punch> sorted = orderedPunches(punches);
        List<Span> spans = IntStream.range(0, sorted.size())
                .filter(i -> sorted.get(i).type() == ClockType.IN && isEntryOfTheDay.test(sorted.get(i).occurredAt()))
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

    public List<Span> overlapping(Instant start, Instant end) {
        return values.stream()
                .filter(span -> span.in().isBefore(end))
                .filter(span -> span.out().map(out -> out.isAfter(start)).orElse(true))
                .toList();
    }

    private static Optional<Instant> outAfter(List<Punch> punches, int i) {
        if (i + 1 == punches.size() || punches.get(i + 1).type() != ClockType.OUT) return Optional.empty();
        return Optional.of(punches.get(i + 1).occurredAt());
    }

    private static List<Punch> orderedPunches(List<Punch> punches) {
        return punches.stream().sorted(Comparator.comparing(Punch::occurredAt)).toList();
    }

}
