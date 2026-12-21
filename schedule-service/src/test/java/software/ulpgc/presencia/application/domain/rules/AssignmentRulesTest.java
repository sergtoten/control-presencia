package software.ulpgc.presencia.application.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.domain.exception.AssignmentOverlap;
import software.ulpgc.presencia.application.model.assignment.Assignment;
import software.ulpgc.presencia.application.model.assignment.DayAssignment;
import software.ulpgc.presencia.application.model.assignment.PeriodAssignment;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AssignmentRulesTest {

    private static final LocalDate JAN_1 = LocalDate.of(2027, 1, 1);
    private static final LocalDate JAN_31 = LocalDate.of(2027, 1, 31);

    private PeriodAssignment period(LocalDate from, LocalDate to) {
        return PeriodAssignment.create("org", "person", "schedule", from, to);
    }

    private DayAssignment day(LocalDate date, String shift) {
        return DayAssignment.create("org", "person", "schedule", date, shift);
    }

    @Test
    void theRangeOfAPeriodIsItsOwn() {
        assertThat(AssignmentRules.rangeOf(period(JAN_1, JAN_31))).isEqualTo(new AssignmentRules.Range(JAN_1, JAN_31));
    }

    @Test
    void theRangeOfADayIsThatSingleDay() {
        assertThat(AssignmentRules.rangeOf(day(JAN_1, "noche"))).isEqualTo(new AssignmentRules.Range(JAN_1, JAN_1));
    }

    @Test
    void onlyDayAssignmentsHaveAShift() {
        assertThat(AssignmentRules.shiftOf(day(JAN_1, "noche"))).contains("noche");
        assertThat(AssignmentRules.shiftOf(day(JAN_1, null))).isEmpty();
        assertThat(AssignmentRules.shiftOf(period(JAN_1, JAN_31))).isEqualTo(Optional.empty());
    }

    @Test
    void detectsAnOverlap() {
        List<Assignment> others = List.of(period(JAN_1, JAN_31));
        assertThatThrownBy(() -> AssignmentRules.validateNoOverlap(period(LocalDate.of(2027, 1, 20), LocalDate.of(2027, 2, 10)), others))
                .isInstanceOf(AssignmentOverlap.class);
    }

    @Test
    void acceptsAssignmentsThatDoNotTouch() {
        List<Assignment> others = List.of(period(JAN_1, JAN_31));
        assertThatCode(() -> AssignmentRules.validateNoOverlap(period(LocalDate.of(2027, 2, 1), LocalDate.of(2027, 2, 10)), others))
                .doesNotThrowAnyException();
    }

    @Test
    void sharingASingleDayIsAnOverlap() {
        List<Assignment> others = List.of(period(JAN_1, JAN_31));
        assertThatThrownBy(() -> AssignmentRules.validateNoOverlap(day(JAN_31, "noche"), others))
                .isInstanceOf(AssignmentOverlap.class);
    }
}
