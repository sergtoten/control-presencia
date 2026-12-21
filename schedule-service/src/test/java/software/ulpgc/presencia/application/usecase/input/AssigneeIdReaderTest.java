package software.ulpgc.presencia.application.usecase.input;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.usecase.Inputs;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class AssigneeIdReaderTest {

    private static final String PERSON = "00000000-0000-0000-0000-0000000000e1";

    @Test
    void absentMeansTheWholeOrganization() {
        assertThat(AssigneeIdReader.optionalFrom(Inputs.of())).contains(Optional.empty());
    }

    @Test
    void readsAValidId() {
        assertThat(AssigneeIdReader.optionalFrom(Inputs.of("assigneeId", PERSON))).contains(Optional.of(PERSON));
    }

    @Test
    void rejectsAMalformedId() {
        assertThat(AssigneeIdReader.optionalFrom(Inputs.of("assigneeId", "zzz"))).isEmpty();
    }
}
