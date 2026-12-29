package software.ulpgc.presencia.application.domain.rules.support;

import software.ulpgc.presencia.application.model.ExpectedSlot;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

record Window(Instant start, Instant end) {

    static Window of(ExpectedSlot slot, LocalDate date, ZoneId zone) {
        LocalDate endDate = slot.endsNextDay() ? date.plusDays(1) : date;
        return new Window(
                date.atTime(slot.start()).atZone(zone).toInstant(),
                endDate.atTime(slot.end()).atZone(zone).toInstant());
    }

    boolean contains(Instant moment) {
        return !moment.isBefore(start) && moment.isBefore(end);
    }

    Duration length() {
        return Duration.between(start, end);
    }
}
