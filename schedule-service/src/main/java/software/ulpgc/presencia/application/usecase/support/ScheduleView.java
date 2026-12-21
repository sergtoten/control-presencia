package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.model.Schedule;

import java.time.DayOfWeek;
import java.util.List;

public record ScheduleView(String scheduleId, String name, String type, List<SlotView> slots, List<String> days) {

    public static ScheduleView of(Schedule schedule) {
        return new ScheduleView(schedule.scheduleId(), schedule.name(), schedule.type().name(),
                schedule.slots().stream().map(SlotView::of).toList(),
                schedule.days().stream().sorted().map(DayOfWeek::name).toList());
    }
}
