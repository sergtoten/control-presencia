package software.ulpgc.presencia.application.usecase.input;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.model.assignment.DayAssignment;
import software.ulpgc.presencia.application.model.assignment.PeriodAssignment;
import software.ulpgc.presencia.application.usecase.Inputs;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class AssignmentsReaderTest {

    private static final String ORG = "00000000-0000-0000-0000-0000000000a0";
    private static final String SCHEDULE = "00000000-0000-0000-0000-0000000000b0";
    private static final String PERSON = "00000000-0000-0000-0000-0000000000e1";

    private Optional<List<Assignment>> read(String json) {
        return AssignmentsReader.from(Inputs.of("assignments", json), ORG, SCHEDULE, new software.ulpgc.presencia.infrastructure.adapters.deserializer.AssignmentsJsonDeserializer());
    }

    private String entry(String fields) {
        return "[{\"personId\":\"" + PERSON + "\"," + fields + "}]";
    }

    @Test
    void readsAPeriodEntry() {
        List<Assignment> result = read(entry("\"from\":\"2027-01-01\",\"to\":\"2027-01-31\"")).orElseThrow();
        assertThat(result).hasSize(1);
        assertThat(result.getFirst()).isInstanceOfSatisfying(PeriodAssignment.class, period -> {
            assertThat(period.personId()).isEqualTo(PERSON);
            assertThat(period.organizationId()).isEqualTo(ORG);
            assertThat(period.scheduleId()).isEqualTo(SCHEDULE);
            assertThat(period.from()).isEqualTo(LocalDate.of(2027, 1, 1));
            assertThat(period.to()).isEqualTo(LocalDate.of(2027, 1, 31));
        });
    }

    @Test
    void readsADayEntryWithShift() {
        Assignment result = read(entry("\"date\":\"2027-02-03\",\"shift\":\"noche\"")).orElseThrow().getFirst();
        assertThat(result).isInstanceOfSatisfying(DayAssignment.class, day -> {
            assertThat(day.date()).isEqualTo(LocalDate.of(2027, 2, 3));
            assertThat(day.shiftName()).isEqualTo("noche");
        });
    }

    @Test
    void readsADayEntryWithoutShift() {
        Assignment result = read(entry("\"date\":\"2027-02-03\"")).orElseThrow().getFirst();
        assertThat(result).isInstanceOfSatisfying(DayAssignment.class, day -> assertThat(day.shiftName()).isNull());
    }

    @Test
    void rejectsDateMixedWithPeriod() {
        assertThat(read(entry("\"date\":\"2027-02-03\",\"from\":\"2027-02-01\""))).isEmpty();
    }

    @Test
    void rejectsPeriodEndingBeforeItStarts() {
        assertThat(read(entry("\"from\":\"2027-02-10\",\"to\":\"2027-02-01\""))).isEmpty();
    }

    @Test
    void rejectsAPersonThatIsNotAUuid() {
        assertThat(read("[{\"personId\":\"x\",\"from\":\"2027-01-01\",\"to\":\"2027-01-31\"}]")).isEmpty();
    }

    @Test
    void rejectsAShiftOnAPeriodEntry() {
        assertThat(read(entry("\"from\":\"2027-01-01\",\"to\":\"2027-01-31\",\"shift\":\"noche\""))).isEmpty();
    }

    @Test
    void rejectsAnEmptyList() {
        assertThat(read("[]")).isEmpty();
    }

    @Test
    void rejectsANullElement() {
        assertThat(read("[null]")).isEmpty();
    }
}
