package software.ulpgc.presencia.application.usecase.input;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.usecase.Inputs;

import java.time.DayOfWeek;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DaysReaderTest {

    @Test
    void absentMeansNoDays() {
        assertThat(DaysReader.from(Inputs.of(), new software.ulpgc.presencia.infrastructure.adapters.deserializer.DaysJsonDeserializer())).contains(Set.of());
    }

    @Test
    void readsValidDays() {
        assertThat(DaysReader.from(Inputs.of("days", "[\"monday\",\"FRIDAY\"]"), new software.ulpgc.presencia.infrastructure.adapters.deserializer.DaysJsonDeserializer()))
                .contains(Set.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY));
    }

    @Test
    void rejectsADayThatDoesNotExist() {
        assertThat(DaysReader.from(Inputs.of("days", "[\"FUNDAY\"]"), new software.ulpgc.presencia.infrastructure.adapters.deserializer.DaysJsonDeserializer())).isEmpty();
    }

    @Test
    void rejectsMoreThanSevenDays() {
        assertThat(DaysReader.from(Inputs.of("days", "[\"MONDAY\",\"MONDAY\",\"MONDAY\",\"MONDAY\",\"MONDAY\",\"MONDAY\",\"MONDAY\",\"MONDAY\"]"), new software.ulpgc.presencia.infrastructure.adapters.deserializer.DaysJsonDeserializer())).isEmpty();
    }
}
