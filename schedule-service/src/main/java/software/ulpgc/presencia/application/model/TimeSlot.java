package software.ulpgc.presencia.application.model;

import java.time.LocalTime;
import java.util.Optional;

public record TimeSlot(LocalTime start, LocalTime end, Optional<String> name) {

    public boolean isFullDay() {
        return start.equals(end);
    }

    public boolean endsNextDay() {
        return !end.isAfter(start);
    }
}
