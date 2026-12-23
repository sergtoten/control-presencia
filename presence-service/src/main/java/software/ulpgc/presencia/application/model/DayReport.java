package software.ulpgc.presencia.application.model;

import java.time.Duration;
import java.time.LocalDate;

public record DayReport(
        String personId,
        LocalDate date,
        DayStatus status,
        Duration expectedHours,
        Duration workingHours,
        Duration retardation,
        Duration earlyDeparture) {
}
