package software.ulpgc.presencia.application.usecase.input;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.model.ScheduleType;
import software.ulpgc.presencia.application.usecase.Inputs;

import static org.assertj.core.api.Assertions.assertThat;

class ScheduleTypeReaderTest {

    @Test
    void readsATypeIgnoringCase() {
        assertThat(ScheduleTypeReader.from(Inputs.of("type", "split"))).contains(ScheduleType.SPLIT);
    }

    @Test
    void rejectsAnUnknownType() {
        assertThat(ScheduleTypeReader.from(Inputs.of("type", "WEEKEND"))).isEmpty();
    }

    @Test
    void rejectsAMissingType() {
        assertThat(ScheduleTypeReader.from(Inputs.of())).isEmpty();
    }
}
