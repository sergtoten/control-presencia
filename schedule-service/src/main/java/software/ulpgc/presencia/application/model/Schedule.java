package software.ulpgc.presencia.application.model;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public record Schedule(String scheduleId, String name, String organizationId, ScheduleType type, List<TimeSlot> slots, Set<DayOfWeek> days) {

    public Schedule {
        slots = List.copyOf(slots);
        days = Set.copyOf(days);
    }

    public static Schedule create(String name, String organizationId, ScheduleType type, List<TimeSlot> slots, Set<DayOfWeek> days) {
        return new Schedule(UUID.randomUUID().toString(), name, organizationId, type, slots, days);
    }

}
