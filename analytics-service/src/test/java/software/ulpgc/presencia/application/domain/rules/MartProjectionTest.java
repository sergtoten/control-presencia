package software.ulpgc.presencia.application.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.model.ActivityCount;
import software.ulpgc.presencia.application.model.AttendanceDay;
import software.ulpgc.presencia.application.model.IncidentCount;
import software.ulpgc.presencia.application.model.MartChanges;
import software.ulpgc.presencia.application.model.event.ClockPunched;
import software.ulpgc.presencia.application.model.event.ClockRefused;
import software.ulpgc.presencia.application.model.event.IncidentRecorded;
import software.ulpgc.presencia.application.model.event.OtherActivity;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class MartProjectionTest {

    private static final Instant AT = Instant.parse("2026-12-14T09:00:00Z");
    private static final LocalDate DAY = LocalDate.of(2026, 12, 14);
    private static final Optional<String> ORG = Optional.of("org");

    private final MartProjection projection = new MartProjection(ZoneId.of("Atlantic/Canary"));

    @Test
    void aQrEntryCountsAsEntryAndQr() {
        MartChanges changes = projection.of(new ClockPunched("1", AT, ORG, "ana", true, true));

        assertThat(changes.attendance()).containsExactly(new AttendanceDay("org", "ana", DAY, 1, 0, 1, 0, 0));
        assertThat(changes.activity()).containsExactly(new ActivityCount("org", DAY, "ClockRecorded", 1));
    }

    @Test
    void aTypedExitCountsAsExitAndCode() {
        MartChanges changes = projection.of(new ClockPunched("1", AT, ORG, "ana", false, false));

        assertThat(changes.attendance()).containsExactly(new AttendanceDay("org", "ana", DAY, 0, 1, 0, 1, 0));
    }

    @Test
    void aRefusedPunchCountsAsRejected() {
        MartChanges changes = projection.of(new ClockRefused("1", AT, ORG, "ana"));

        assertThat(changes.attendance()).containsExactly(new AttendanceDay("org", "ana", DAY, 0, 0, 0, 0, 1));
    }

    @Test
    void anIncidentCountsInTheMonthItIsAbout() {
        MartChanges changes = projection.of(new IncidentRecorded("1", AT, ORG, "ana", "OTHER", LocalDate.of(2026, 11, 30)));

        assertThat(changes.incidents())
                .containsExactly(new IncidentCount("org", "ana", YearMonth.of(2026, 11), "OTHER", 1));
    }

    @Test
    void anyOtherEventOnlyCountsAsActivity() {
        MartChanges changes = projection.of(new OtherActivity("1", AT, ORG, "ScheduleDefined"));

        assertThat(changes.activity()).containsExactly(new ActivityCount("org", DAY, "ScheduleDefined", 1));
        assertThat(changes.attendance()).isEmpty();
        assertThat(changes.incidents()).isEmpty();
    }

    @Test
    void anEventWithoutOrganizationAddsNothing() {
        MartChanges changes = projection.of(new OtherActivity("1", AT, Optional.empty(), "LoggedIn"));

        assertThat(changes).isEqualTo(MartChanges.none());
    }
}
