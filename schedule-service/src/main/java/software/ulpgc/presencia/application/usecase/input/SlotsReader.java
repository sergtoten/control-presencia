package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.ports.Deserializer;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

public final class SlotsReader {

    static final String SLOTS = "slots";
    static final int MAX_SLOTS = 50;
    static final int MAX_NAME_LENGTH = 50;

    public static Optional<List<TimeSlot>> from(UseCase.Input input, Deserializer<List<SlotEntry>> deserializer) {
        String raw = input.get(SLOTS);
        if (raw == null) return Optional.empty();
        try {
            List<SlotEntry> entries = deserializer.deserialize(raw);
            return entries == null || entries.size() > MAX_SLOTS ? Optional.empty() : toSlots(entries);
        } catch (IllegalArgumentException | DateTimeParseException e) {
            return Optional.empty();
        }
    }

    private static Optional<List<TimeSlot>> toSlots(List<SlotEntry> entries) {
        List<TimeSlot> slots = entries.stream().map(SlotsReader::toSlot).flatMap(Optional::stream).toList();
        return slots.size() == entries.size() ? Optional.of(slots) : Optional.empty();
    }

    private static Optional<TimeSlot> toSlot(SlotEntry dto) {
        if (dto == null || dto.start() == null || dto.end() == null || !validName(dto.name())) return Optional.empty();
        return Optional.of(new TimeSlot(LocalTime.parse(dto.start().trim()), LocalTime.parse(dto.end().trim()),
                Optional.ofNullable(dto.name()).map(String::trim)));
    }

    private static boolean validName(String name) {
        return name == null || (!name.isBlank() && name.trim().length() <= MAX_NAME_LENGTH);
    }
}
