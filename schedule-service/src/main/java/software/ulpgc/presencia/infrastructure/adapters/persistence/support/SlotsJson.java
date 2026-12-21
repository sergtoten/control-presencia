package software.ulpgc.presencia.infrastructure.adapters.persistence.support;

import com.google.gson.Gson;
import software.ulpgc.presencia.application.model.TimeSlot;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class SlotsJson {

    private record SlotDto(String start, String end, String name) {}

    private static final Gson GSON = new Gson();

    private SlotsJson() {
    }

    public static String toJson(List<TimeSlot> slots) {
        return GSON.toJson(slots.stream().map(SlotsJson::toDto).toList());
    }

    public static List<TimeSlot> slotsFrom(String json) {
        return Arrays.stream(GSON.fromJson(json, SlotDto[].class)).map(SlotsJson::toSlot).toList();
    }

    public static String daysToJson(Set<DayOfWeek> days) {
        return GSON.toJson(days.stream().map(DayOfWeek::name).sorted().toList());
    }

    public static Set<DayOfWeek> daysFrom(String json) {
        return Arrays.stream(GSON.fromJson(json, String[].class)).map(DayOfWeek::valueOf).collect(Collectors.toSet());
    }

    private static SlotDto toDto(TimeSlot slot) {
        return new SlotDto(slot.start().toString(), slot.end().toString(), slot.name().orElse(null));
    }

    private static TimeSlot toSlot(SlotDto dto) {
        return new TimeSlot(LocalTime.parse(dto.start()), LocalTime.parse(dto.end()), Optional.ofNullable(dto.name()));
    }
}
