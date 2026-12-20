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

class SplitRuleTest {

    private final SplitRule rule = new SplitRule();
    private final Schedule restaurant = schedule(ScheduleType.SPLIT, List.of(slot("10:00", "14:00"), slot("17:00", "21:00")), WEEKDAYS);

    @Test
    void acceptsTwoSeparatedSlots() {
        assertThatCode(() -> rule.validateSlots(restaurant.slots(), WEEKDAYS)).doesNotThrowAnyException();
    }

    @Test
    void acceptsSlotsGivenOutOfOrder() {
        assertThatCode(() -> rule.validateSlots(List.of(slot("17:00", "21:00"), slot("10:00", "14:00")), WEEKDAYS))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsASingleSlot() {
        assertThatThrownBy(() -> rule.validateSlots(List.of(slot("10:00", "14:00")), WEEKDAYS))
                .isInstanceOf(InvalidSlots.class);
    }

    @Test
    void rejectsNoDays() {
        assertThatThrownBy(() -> rule.validateSlots(restaurant.slots(), Set.of())).isInstanceOf(InvalidSlots.class);
    }

    @Test
    void rejectsOverlappingSlots() {
        assertThatThrownBy(() -> rule.validateSlots(List.of(slot("10:00", "15:00"), slot("14:00", "21:00")), WEEKDAYS))
                .isInstanceOf(InvalidSlots.class);
    }

    @Test
    void rejectsASlotCrossingMidnight() {
        assertThatThrownBy(() -> rule.validateSlots(List.of(slot("10:00", "14:00"), slot("22:00", "02:00")), WEEKDAYS))
                .isInstanceOf(InvalidSlots.class);
    }

    @Test
    void acceptsAPeriodAssignment() {
        assertThatCode(() -> rule.validateAssignment(period(restaurant), restaurant)).doesNotThrowAnyException();
    }

    @Test
    void rejectsADayAssignment() {
        assertThatThrownBy(() -> rule.validateAssignment(day(restaurant, MONDAY, "x"), restaurant))
                .isInstanceOf(AssignmentTypeMismatch.class);
    }

    @Test
    void returnsBothSlotsOnAWorkingDay() {
        assertThat(rule.slotsOn(MONDAY, restaurant, period(restaurant))).isEqualTo(restaurant.slots());
    }

    @Test
    void returnsNothingOnANonWorkingDay() {
        assertThat(rule.slotsOn(SUNDAY, restaurant, period(restaurant))).isEmpty();
    }
}
