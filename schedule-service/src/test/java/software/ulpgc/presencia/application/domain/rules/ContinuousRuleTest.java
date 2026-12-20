package software.ulpgc.presencia.application.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.domain.exception.AssignmentTypeMismatch;
import software.ulpgc.presencia.application.domain.exception.InvalidSlots;
import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.ScheduleType;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static software.ulpgc.presencia.application.domain.rules.RuleFixtures.*;

class ContinuousRuleTest {

    private final ContinuousRule rule = new ContinuousRule();
    private final Schedule office = schedule(ScheduleType.CONTINUOUS, List.of(slot("08:00", "15:00")), WEEKDAYS);

    @Test
    void acceptsOneSlotWithDays() {
        assertThatCode(() -> rule.validateSlots(office.slots(), WEEKDAYS)).doesNotThrowAnyException();
    }

    @Test
    void rejectsTwoSlots() {
        assertThatThrownBy(() -> rule.validateSlots(List.of(slot("08:00", "12:00"), slot("13:00", "15:00")), WEEKDAYS))
                .isInstanceOf(InvalidSlots.class);
    }

    @Test
    void rejectsNoDays() {
        assertThatThrownBy(() -> rule.validateSlots(office.slots(), Set.of())).isInstanceOf(InvalidSlots.class);
    }

    @Test
    void rejectsA24HourSlot() {
        assertThatThrownBy(() -> rule.validateSlots(List.of(slot("08:00", "08:00")), WEEKDAYS))
                .isInstanceOf(InvalidSlots.class);
    }

    @Test
    void acceptsASlotCrossingMidnight() {
        assertThatCode(() -> rule.validateSlots(List.of(slot("22:00", "06:00")), WEEKDAYS)).doesNotThrowAnyException();
    }

    @Test
    void acceptsAPeriodAssignment() {
        assertThatCode(() -> rule.validateAssignment(period(office), office)).doesNotThrowAnyException();
    }

    @Test
    void rejectsADayAssignment() {
        assertThatThrownBy(() -> rule.validateAssignment(day(office, MONDAY, "x"), office))
                .isInstanceOf(AssignmentTypeMismatch.class);
    }

    @Test
    void returnsTheSlotOnAWorkingDay() {
        assertThat(rule.slotsOn(MONDAY, office, period(office))).isEqualTo(office.slots());
    }

    @Test
    void returnsNothingOnANonWorkingDay() {
        assertThat(rule.slotsOn(SUNDAY, office, period(office))).isEmpty();
    }
}
