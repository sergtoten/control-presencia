package software.ulpgc.presencia.application.domain.rules;

import software.ulpgc.presencia.application.domain.rules.support.Alerts;
import software.ulpgc.presencia.application.domain.rules.support.EntryDay;
import software.ulpgc.presencia.application.domain.rules.support.Punctuality;
import software.ulpgc.presencia.application.domain.rules.support.Spans;
import software.ulpgc.presencia.application.model.DayReport;
import software.ulpgc.presencia.application.model.DayStatus;
import software.ulpgc.presencia.application.model.ExpectedSlot;
import software.ulpgc.presencia.application.model.Punch;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

public class PresenceRules {

    private PresenceRules() {
    }

    public static DayReport evaluate(String personId, LocalDate date, Map<LocalDate, List<ExpectedSlot>> slotsByDay,
                                     List<Punch> punches, Instant now, ZoneId zone) {
        List<ExpectedSlot> slots = slotsByDay.getOrDefault(date, List.of());
        Spans spans = Spans.of(punches, in -> EntryDay.of(in, slotsByDay, zone).equals(date));
        return toDayReport(personId, date, now, zone, spans, slots);
    }

    private static DayReport toDayReport(String personId, LocalDate date,
                                         Instant now, ZoneId zone, Spans spans, List<ExpectedSlot> slots) {
        return new DayReport(personId, date,
                statusOf(spans, slots, date, now, zone),
                expectedHours(slots),
                spans.worked(),
                Punctuality.lateness(spans, slots, date, zone),
                Punctuality.earlyDeparture(spans, slots, date, now, zone));
    }

    private static Duration expectedHours(List<ExpectedSlot> slots) {
        return slots.stream()
                .map(ExpectedSlot::duration)
                .reduce(Duration.ZERO, Duration::plus);
    }

    private static DayStatus statusOf(Spans spans, List<ExpectedSlot> slots, LocalDate date, Instant now, ZoneId zone) {
        if (slots.isEmpty()) return DayStatus.NOT_SCHEDULED;
        if (spans.isEmpty()) return statusWithoutPunches(slots, date, now, zone);
        if (spans.hasOpen()) return statusWithOpenEntry(spans, slots, date, now, zone);
        return DayStatus.PRESENT;
    }

    private static DayStatus statusWithOpenEntry(Spans spans, List<ExpectedSlot> slots, LocalDate date,
                                                 Instant now, ZoneId zone) {
        return Alerts.missingExit(spans, slots, date, now, zone) ? DayStatus.MISSING_EXIT : DayStatus.PENDING_EXIT;
    }

    private static DayStatus statusWithoutPunches(List<ExpectedSlot> slots, LocalDate date,
                                                  Instant now, ZoneId zone) {
        return Alerts.isAbsenceDue(slots, date, now, zone) ? DayStatus.ABSENT : DayStatus.NOT_STARTED;
    }
}
