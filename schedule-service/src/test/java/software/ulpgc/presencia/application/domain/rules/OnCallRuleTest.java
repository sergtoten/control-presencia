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

class OnCallRuleTest {

    private final OnCallRule rule = new OnCallRule();
    private final Schedule onCall = schedule(ScheduleType.ON_CALL, List.of(slot("08:00", "08:00")), Set.of());

    @Test
    void acceptsOne24HourSlotWithoutDays() {
        assertThatCode(() -> rule.validateSlots(onCall.slots(), Set.of())).doesNotThrowAnyException();
    }

    @Test
    void rejectsAShorterSlot() {
        assertThatThrownBy(() -> rule.validateSlots(List.of(slot("08:00", "16:00")), Set.of()))
                .isInstanceOf(InvalidSlots.class);
    }

    @Test
    void rejectsTwoSlots() {
        assertThatThrownBy(() -> rule.validateSlots(List.of(slot("08:00", "08:00"), slot("09:00", "09:00")), Set.of()))
                .isInstanceOf(InvalidSlots.class);
    }

    @Test
    void rejectsDays() {
        assertThatThrownBy(() -> rule.validateSlots(onCall.slots(), WEEKDAYS)).isInstanceOf(InvalidSlots.class);
    }

    @Test
    void acceptsADayAssignment() {
        assertThatCode(() -> rule.validateAssignment(day(onCall, MONDAY, "unused"), onCall)).doesNotThrowAnyException();
    }

    @Test
    void rejectsAPeriodAssignment() {
        assertThatThrownBy(() -> rule.validateAssignment(period(onCall), onCall))
                .isInstanceOf(AssignmentTypeMismatch.class);
    }

    @Test
    void returnsTheSlotOnTheOnCallDate() {
        assertThat(rule.slotsOn(MONDAY, onCall, day(onCall, MONDAY, "unused"))).isEqualTo(onCall.slots());
    }

    @Test
    void returnsNothingOnAnotherDate() {
        assertThat(rule.slotsOn(SUNDAY, onCall, day(onCall, MONDAY, "unused"))).isEmpty();
    }
}
