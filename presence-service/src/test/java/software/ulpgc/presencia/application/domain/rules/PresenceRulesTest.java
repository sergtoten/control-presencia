package software.ulpgc.presencia.application.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.DayReport;
import software.ulpgc.presencia.application.model.DayStatus;
import software.ulpgc.presencia.application.model.ExpectedSlot;
import software.ulpgc.presencia.application.model.Punch;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PresenceRulesTest {
    private static final ZoneId ZONE = ZoneId.of("Atlantic/Canary");
    private static final LocalDate DAY = LocalDate.of(2026, 12, 14);
    private static final List<ExpectedSlot> OFFICE = List.of(slot("08:00", "15:00"));
    private static final List<ExpectedSlot> SPLIT = List.of(slot("10:00", "14:00"), slot("17:00", "21:00"));
    private static final List<ExpectedSlot> NIGHT = List.of(slot("22:00", "06:00"));

    @Test
    void dayWithoutScheduleAndWithoutPunches() {
        DayReport report = evaluate(List.of(), List.of(), at("12:00"));

        assertThat(report.status()).isEqualTo(DayStatus.NOT_SCHEDULED);
        assertThat(report.expectedHours()).isZero();
        assertThat(report.workingHours()).isZero();
        assertThat(report.retardation()).isZero();
        assertThat(report.earlyDeparture()).isZero();
    }

    @Test
    void dayWithoutScheduleStillCountsWorkedHours() {
        DayReport report = evaluate(List.of(), List.of(in("09:00"), out("11:00")), at("12:00"));

        assertThat(report.status()).isEqualTo(DayStatus.NOT_SCHEDULED);
        assertThat(report.workingHours()).isEqualTo(Duration.ofHours(2));
    }

    @Test
    void notStartedUntilTheGracePeriodEnds() {
        DayReport report = evaluate(OFFICE, List.of(), at("08:10"));

        assertThat(report.status()).isEqualTo(DayStatus.NOT_STARTED);
    }

    @Test
    void absentAfterTheGracePeriodWithoutPunches() {
        DayReport report = evaluate(OFFICE, List.of(), at("08:11"));

        assertThat(report.status()).isEqualTo(DayStatus.ABSENT);
    }

    @Test
    void absenceUsesTheEarliestSlotEvenIfSlotsAreUnordered() {
        List<ExpectedSlot> unordered = List.of(slot("17:00", "21:00"), slot("10:00", "14:00"));

        DayReport report = evaluate(unordered, List.of(), at("10:30"));

        assertThat(report.status()).isEqualTo(DayStatus.ABSENT);
    }

    @Test
    void completeDayOnTime() {
        DayReport report = evaluate(OFFICE, List.of(in("08:00"), out("15:00")), at("16:00"));

        assertThat(report.status()).isEqualTo(DayStatus.PRESENT);
        assertThat(report.expectedHours()).isEqualTo(Duration.ofHours(7));
        assertThat(report.workingHours()).isEqualTo(Duration.ofHours(7));
        assertThat(report.retardation()).isZero();
        assertThat(report.earlyDeparture()).isZero();
    }

    @Test
    void entryWithinTheGracePeriodIsNotLate() {
        DayReport report = evaluate(OFFICE, List.of(in("08:08"), out("15:00")), at("16:00"));

        assertThat(report.retardation()).isZero();
    }

    @Test
    void lateEntryIsCountedFromTheSlotStart() {
        DayReport report = evaluate(OFFICE, List.of(in("08:25"), out("15:00")), at("16:00"));

        assertThat(report.retardation()).isEqualTo(Duration.ofMinutes(25));
    }

    @Test
    void splitDayLateOnlyInTheAfternoon() {
        List<Punch> punches = List.of(in("10:00"), out("14:00"), in("17:25"), out("21:00"));

        DayReport report = evaluate(SPLIT, punches, at("22:00"));

        assertThat(report.retardation()).isEqualTo(Duration.ofMinutes(25));
        assertThat(report.earlyDeparture()).isZero();
        assertThat(report.workingHours()).isEqualTo(Duration.ofMinutes(455));
    }

    @Test
    void splitDayAfternoonIsNotEarlyDepartureBeforeItEnds() {
        DayReport report = evaluate(SPLIT, List.of(in("10:00"), out("14:00")), at("18:00"));

        assertThat(report.status()).isEqualTo(DayStatus.PRESENT);
        assertThat(report.earlyDeparture()).isZero();
    }

    @Test
    void splitDayWithoutReturningCountsTheWholeAfternoon() {
        DayReport report = evaluate(SPLIT, List.of(in("10:00"), out("14:00")), at("22:00"));

        assertThat(report.earlyDeparture()).isEqualTo(Duration.ofHours(4));
    }

    @Test
    void leavingBeforeTheEndIsEarlyDeparture() {
        DayReport report = evaluate(OFFICE, List.of(in("08:00"), out("14:30")), at("16:00"));

        assertThat(report.earlyDeparture()).isEqualTo(Duration.ofMinutes(30));
    }

    @Test
    void entryWithoutExitIsPending() {
        DayReport report = evaluate(OFFICE, List.of(in("08:00")), at("16:00"));

        assertThat(report.status()).isEqualTo(DayStatus.PENDING_EXIT);
        assertThat(report.workingHours()).isZero();
        assertThat(report.earlyDeparture()).isZero();
    }

    @Test
    void openEntryIsStillPendingWithinTheExitMargin() {
        DayReport report = evaluate(OFFICE, List.of(in("08:00")), at("16:00"));

        assertThat(report.status()).isEqualTo(DayStatus.PENDING_EXIT);
    }

    @Test
    void openEntryAfterTheExitMarginIsAMissingExit() {
        DayReport report = evaluate(OFFICE, List.of(in("08:00")), at("16:01"));

        assertThat(report.status()).isEqualTo(DayStatus.MISSING_EXIT);
    }

    @Test
    void splitDayForgottenMorningExitIsMissing() {
        DayReport report = evaluate(SPLIT, List.of(in("10:00")), at("17:30"));

        assertThat(report.status()).isEqualTo(DayStatus.MISSING_EXIT);
    }

    @Test
    void openAfternoonEntryIsPendingAfterACompleteMorning() {
        DayReport report = evaluate(SPLIT, List.of(in("10:00"), out("14:00"), in("17:00")), at("18:00"));

        assertThat(report.status()).isEqualTo(DayStatus.PENDING_EXIT);
    }

    @Test
    void openNightShiftIsPendingUntilItEndsTheNextDay() {
        DayReport before = evaluate(NIGHT, List.of(in("22:00")), instant(DAY.plusDays(1), "05:00"));
        DayReport after = evaluate(NIGHT, List.of(in("22:00")), instant(DAY.plusDays(1), "07:01"));

        assertThat(before.status()).isEqualTo(DayStatus.PENDING_EXIT);
        assertThat(after.status()).isEqualTo(DayStatus.MISSING_EXIT);
    }

    @Test
    void nightShiftCrossingMidnight() {
        List<Punch> punches = List.of(in("22:00"), punch(ClockType.OUT, DAY.plusDays(1), "06:00"));

        DayReport report = evaluate(NIGHT, punches, instant(DAY.plusDays(1), "07:00"));

        assertThat(report.status()).isEqualTo(DayStatus.PRESENT);
        assertThat(report.expectedHours()).isEqualTo(Duration.ofHours(8));
        assertThat(report.workingHours()).isEqualTo(Duration.ofHours(8));
        assertThat(report.retardation()).isZero();
        assertThat(report.earlyDeparture()).isZero();
    }

    @Test
    void arrivingAfterTheSlotEndedIsDelayForTheWholeSlot() {
        DayReport report = evaluate(OFFICE, List.of(in("16:00"), out("17:00")), at("18:00"));

        assertThat(report.retardation()).isEqualTo(Duration.ofHours(7));
        assertThat(report.earlyDeparture()).isZero();
        assertThat(report.workingHours()).isEqualTo(Duration.ofHours(1));
    }

    @Test
    void comingOnlyInTheAfternoonIsBeingLateForTheMorning() {
        DayReport report = evaluate(SPLIT, List.of(in("17:00"), out("21:00")), at("22:00"));

        assertThat(report.retardation()).isEqualTo(Duration.ofHours(4));
        assertThat(report.earlyDeparture()).isZero();
    }

    @Test
    void neverComingCountsAsEarlyDepartureAndNotAsDelay() {
        DayReport report = evaluate(OFFICE, List.of(), at("18:00"));

        assertThat(report.retardation()).isZero();
        assertThat(report.earlyDeparture()).isEqualTo(Duration.ofHours(7));
    }

    private static DayReport evaluate(List<ExpectedSlot> slots, List<Punch> punches, Instant now) {
        return PresenceRules.evaluate("person", DAY, Map.of(DAY, slots), punches, now, ZONE);
    }

    private static ExpectedSlot slot(String start, String end) {
        return new ExpectedSlot(LocalTime.parse(start), LocalTime.parse(end));
    }

    private static Punch in(String time) {
        return punch(ClockType.IN, DAY, time);
    }

    private static Punch out(String time) {
        return punch(ClockType.OUT, DAY, time);
    }

    private static Punch punch(ClockType type, LocalDate date, String time) {
        return new Punch(type, instant(date, time));
    }

    private static Instant at(String time) {
        return instant(DAY, time);
    }

    private static Instant instant(LocalDate date, String time) {
        return LocalDateTime.of(date, LocalTime.parse(time)).atZone(ZONE).toInstant();
    }
}
