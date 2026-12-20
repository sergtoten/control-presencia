package software.ulpgc.presencia.application.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.domain.exception.AssignmentTypeMismatch;
import software.ulpgc.presencia.application.domain.exception.InvalidSlots;
import software.ulpgc.presencia.application.domain.exception.ShiftNotInSchedule;
import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.ScheduleType;
import software.ulpgc.presencia.application.model.TimeSlot;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static software.ulpgc.presencia.application.domain.rules.RuleFixtures.*;

class ShiftRuleTest {

    private final ShiftRule rule = new ShiftRule();
    private final TimeSlot morning = slot("morning", "06:00", "14:00");
    private final TimeSlot night = slot("night", "22:00", "06:00");
    private final Schedule hospital = schedule(ScheduleType.SHIFTS, List.of(morning, slot("afternoon", "14:00", "22:00"), night), Set.of());

    @Test
    void acceptsNamedShiftsWithoutDays() {
        assertThatCode(() -> rule.validateSlots(hospital.slots(), Set.of())).doesNotThrowAnyException();
    }

    @Test
    void acceptsAShiftCrossingMidnight() {
        assertThatCode(() -> rule.validateSlots(List.of(night), Set.of())).doesNotThrowAnyException();
    }

    @Test
    void rejectsNoShifts() {
        assertThatThrownBy(() -> rule.validateSlots(List.of(), Set.of())).isInstanceOf(InvalidSlots.class);
    }

    @Test
    void rejectsAShiftWithoutName() {
        assertThatThrownBy(() -> rule.validateSlots(List.of(morning, slot("14:00", "22:00")), Set.of()))
                .isInstanceOf(InvalidSlots.class);
    }

    @Test
    void rejectsRepeatedNames() {
        assertThatThrownBy(() -> rule.validateSlots(List.of(morning, slot("morning", "14:00", "22:00")), Set.of()))
                .isInstanceOf(InvalidSlots.class);
    }

    @Test
    void rejectsDays() {
        assertThatThrownBy(() -> rule.validateSlots(hospital.slots(), WEEKDAYS)).isInstanceOf(InvalidSlots.class);
    }

    @Test
    void acceptsADayAssignmentWithAnExistingShift() {
        assertThatCode(() -> rule.validateAssignment(day(hospital, MONDAY, "morning"), hospital)).doesNotThrowAnyException();
    }

    @Test
    void rejectsAShiftThatIsNotInTheSchedule() {
        assertThatThrownBy(() -> rule.validateAssignment(day(hospital, MONDAY, "dawn"), hospital))
                .isInstanceOf(ShiftNotInSchedule.class);
    }

    @Test
    void rejectsAPeriodAssignment() {
        assertThatThrownBy(() -> rule.validateAssignment(period(hospital), hospital))
                .isInstanceOf(AssignmentTypeMismatch.class);
    }

    @Test
    void returnsOnlyTheAssignedShiftOnItsDate() {
        assertThat(rule.slotsOn(MONDAY, hospital, day(hospital, MONDAY, "night"))).containsExactly(night);
    }

    @Test
    void returnsNothingOnAnotherDate() {
        assertThat(rule.slotsOn(SUNDAY, hospital, day(hospital, MONDAY, "night"))).isEmpty();
    }

    @Test
    void returnsNothingForAPeriodAssignment() {
        assertThat(rule.slotsOn(MONDAY, hospital, period(hospital))).isEmpty();
    }
}
