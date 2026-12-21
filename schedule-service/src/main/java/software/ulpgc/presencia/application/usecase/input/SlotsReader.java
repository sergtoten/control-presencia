package software.ulpgc.presencia.application.usecase.input;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.TimeSlot;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public final class SlotsReader {

    static final String SLOTS = "slots";
    static final int MAX_SLOTS = 50;
    static final int MAX_NAME_LENGTH = 50;
    private static final Gson GSON = new Gson();

    private record SlotDto(String start, String end, String name) {}

    public static Optional<List<TimeSlot>> from(UseCase.Input input) {
        String raw = input.get(SLOTS);
        if (raw == null) return Optional.empty();
        try {
            SlotDto[] dtos = GSON.fromJson(raw, SlotDto[].class);
            return dtos == null || dtos.length > MAX_SLOTS ? Optional.empty() : toSlots(dtos);
        } catch (JsonParseException | DateTimeParseException e) {
            return Optional.empty();
        }
    }

    private static Optional<List<TimeSlot>> toSlots(SlotDto[] dtos) {
        List<TimeSlot> slots = Arrays.stream(dtos).map(SlotsReader::toSlot).flatMap(Optional::stream).toList();
        return slots.size() == dtos.length ? Optional.of(slots) : Optional.empty();
    }

    private static Optional<TimeSlot> toSlot(SlotDto dto) {
        if (dto == null || dto.start() == null || dto.end() == null || !validName(dto.name())) return Optional.empty();
        return Optional.of(new TimeSlot(LocalTime.parse(dto.start().trim()), LocalTime.parse(dto.end().trim()),
                Optional.ofNullable(dto.name()).map(String::trim)));
    }

    private static boolean validName(String name) {
        return name == null || (!name.isBlank() && name.trim().length() <= MAX_NAME_LENGTH);
    }
}
