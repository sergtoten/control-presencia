package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.domain.rules.PresenceRules;
import software.ulpgc.presencia.application.model.DayReport;
import software.ulpgc.presencia.application.model.ExpectedSlot;
import software.ulpgc.presencia.application.model.Punch;
import software.ulpgc.presencia.application.ports.directory.ExpectedSlotsDirectory;
import software.ulpgc.presencia.application.ports.directory.PunchDirectory;
import software.ulpgc.presencia.application.ports.system.Clock;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class DayReports {
    private final Clock clock;
    private final ZoneId zone;
    private final PunchDirectory punchDirectory;
    private final ExpectedSlotsDirectory slotsDirectory;

    public DayReports(Clock clock, ZoneId zone, PunchDirectory punchDirectory,
                      ExpectedSlotsDirectory slotsDirectory) {
        this.clock = clock;
        this.zone = zone;
        this.punchDirectory = punchDirectory;
        this.slotsDirectory = slotsDirectory;
    }

    public List<DayReport> between(String callerId, String organizationId, String personId,
                                   LocalDate from, LocalDate to) {
        List<Punch> punches = punchesAround(callerId, organizationId, personId, from, to);
        Map<LocalDate, List<ExpectedSlot>> slots = slotsByDayAround(callerId, organizationId, personId, from, to);
        return evaluateEachDay(personId, from, to, slots, punches);
    }

    private List<Punch> punchesAround(String callerId, String organizationId, String personId, LocalDate from, LocalDate to) {
        return punchDirectory.punchOf(callerId, organizationId, personId,
                from.minusDays(1), to.plusDays(1));
    }

    private Map<LocalDate, List<ExpectedSlot>> slotsByDayAround(String callerId, String organizationId, String personId,
                                                          LocalDate from, LocalDate to) {
        return from.minusDays(1).datesUntil(to.plusDays(2))
                .collect(Collectors.toMap(Function.identity(),
                        date -> slotsDirectory.slotsOf(callerId, organizationId, personId, date)));
    }

    private List<DayReport> evaluateEachDay(String personId, LocalDate from, LocalDate to,
                                       Map<LocalDate, List<ExpectedSlot>> slots, List<Punch> punches) {
        Instant now = clock.now();
        return from.datesUntil(to.plusDays(1))
                .map(date -> PresenceRules.evaluate(personId, date, slots, punches, now, zone))
                .toList();
    }
}
