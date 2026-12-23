package software.ulpgc.presencia.application.usecase.input;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.usecase.Inputs;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class SlotsReaderTest {

    private Optional<List<TimeSlot>> read(String json) {
        return SlotsReader.from(Inputs.of("slots", json), new software.ulpgc.presencia.infrastructure.adapters.deserializer.SlotsJsonDeserializer());
    }

    @Test
    void readsSlotsWithAndWithoutName() {
        assertThat(read("[{\"start\":\"08:00\",\"end\":\"15:00\"},{\"start\":\"22:00\",\"end\":\"06:00\",\"name\":\"noche\"}]"))
                .contains(List.of(
                        new TimeSlot(LocalTime.of(8, 0), LocalTime.of(15, 0), Optional.empty()),
                        new TimeSlot(LocalTime.of(22, 0), LocalTime.of(6, 0), Optional.of("noche"))));
    }

    @Test
    void emptyArrayIsValid() {
        assertThat(read("[]")).contains(List.of());
    }

    @Test
    void rejectsAMissingKey() {
        assertThat(SlotsReader.from(Inputs.of(), new software.ulpgc.presencia.infrastructure.adapters.deserializer.SlotsJsonDeserializer())).isEmpty();
    }

    @Test
    void rejectsMalformedJson() {
        assertThat(read("{nope")).isEmpty();
    }

    @Test
    void rejectsAnInvalidHour() {
        assertThat(read("[{\"start\":\"25:00\",\"end\":\"26:00\"}]")).isEmpty();
    }

    @Test
    void rejectsASlotWithoutStart() {
        assertThat(read("[{\"end\":\"15:00\"}]")).isEmpty();
    }

    @Test
    void rejectsABlankName() {
        assertThat(read("[{\"start\":\"08:00\",\"end\":\"15:00\",\"name\":\"  \"}]")).isEmpty();
    }

    @Test
    void rejectsMoreThanFiftySlots() {
        String slot = "{\"start\":\"08:00\",\"end\":\"09:00\"}";
        assertThat(read("[" + String.join(",", java.util.Collections.nCopies(51, slot)) + "]")).isEmpty();
    }
}
