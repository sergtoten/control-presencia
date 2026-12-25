package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.domain.rules.PresenceRules;
import software.ulpgc.presencia.application.model.DayReport;
import software.ulpgc.presencia.application.model.Punch;
import software.ulpgc.presencia.application.ports.directory.ExpectedSlotsDirectory;
import software.ulpgc.presencia.application.ports.directory.PunchDirectory;
import software.ulpgc.presencia.application.ports.system.Clock;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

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
        List<Punch> punches = punchDirectory.punchOf(callerId, organizationId, personId, from, to.plusDays(1));
        Instant now = clock.now();
        return from.datesUntil(to.plusDays(1))
                .map(date -> PresenceRules.evaluate(personId, date,
                        slotsDirectory.slotsOf(callerId, organizationId, personId, date),
                        punches, now, zone))
                .toList();
    }
}
