package software.ulpgc.presencia.application.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.model.Schedule;
import software.ulpgc.presencia.application.model.ScheduleException;
import software.ulpgc.presencia.application.model.ScheduleType;
import software.ulpgc.presencia.application.model.TimeSlot;
import software.ulpgc.presencia.application.model.assignment.Assignment;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.domain.rules.RuleFixtures.*;

class ExpectedSlotsRulesTest {

    private static final TimeSlot SCHEDULED = slot("08:00", "15:00");
    private static final TimeSlot PERSONAL = slot("09:00", "12:00");
    private static final TimeSlot GENERAL = slot("10:00", "11:00");

    private final Schedule office = schedule(ScheduleType.CONTINUOUS, List.of(SCHEDULED), WEEKDAYS);
    private final List<Assignment> assigned = List.of(period(office));
    private final Function<Assignment, List<TimeSlot>> scheduled = assignment -> List.of(SCHEDULED);

    private ScheduleException personal(List<TimeSlot> slots) {
        return ScheduleException.create(ORGANIZATION, Optional.of(PERSON), MONDAY, slots);
    }

    private ScheduleException general(List<TimeSlot> slots) {
        return ScheduleException.create(ORGANIZATION, Optional.empty(), MONDAY, slots);
    }

    private List<TimeSlot> resolve(List<ScheduleException> exceptions, List<Assignment> assignments) {
        return ExpectedSlotsRules.resolve(PERSON, MONDAY, exceptions, assignments, scheduled);
    }

    @Test
    void withoutExceptionsTheScheduleApplies() {
        assertThat(resolve(List.of(), assigned)).containsExactly(SCHEDULED);
    }

    @Test
    void noAssignmentCoveringTheDateMeansNothing() {
        assertThat(resolve(List.of(), List.of())).isEmpty();
        assertThat(ExpectedSlotsRules.resolve(PERSON, LocalDate.of(2027, 3, 1), List.of(), assigned, scheduled)).isEmpty();
    }

    @Test
    void aPersonalExceptionReplacesTheSchedule() {
        assertThat(resolve(List.of(personal(List.of(PERSONAL))), assigned)).containsExactly(PERSONAL);
    }

    @Test
    void aPersonalExceptionAppliesEvenWithoutAssignment() {
        assertThat(resolve(List.of(personal(List.of(PERSONAL))), List.of())).containsExactly(PERSONAL);
    }

    @Test
    void anOrganizationWideExceptionReplacesTheScheduleOfAnAssignedPerson() {
        assertThat(resolve(List.of(general(List.of(GENERAL))), assigned)).containsExactly(GENERAL);
        assertThat(resolve(List.of(general(List.of())), assigned)).isEmpty();
    }

    @Test
    void anOrganizationWideExceptionDoesNotGiveSlotsToAnUnassignedPerson() {
        assertThat(resolve(List.of(general(List.of(GENERAL))), List.of())).isEmpty();
    }

    @Test
    void aPersonalExceptionBeatsTheOrganizationWideOne() {
        assertThat(resolve(List.of(general(List.of()), personal(List.of(PERSONAL))), assigned)).containsExactly(PERSONAL);
    }

    @Test
    void anotherPersonsExceptionDoesNotApply() {
        ScheduleException other = ScheduleException.create(ORGANIZATION, Optional.of("someone-else"), MONDAY, List.of(PERSONAL));
        assertThat(resolve(List.of(other), assigned)).containsExactly(SCHEDULED);
    }

    @Test
    void theScheduleIsOnlyConsultedWhenNoExceptionApplies() {
        Function<Assignment, List<TimeSlot>> mustNotBeCalled = assignment -> { throw new AssertionError("schedule consulted"); };
        assertThat(ExpectedSlotsRules.resolve(PERSON, MONDAY, List.of(general(List.of(GENERAL))), assigned, mustNotBeCalled))
                .containsExactly(GENERAL);
        assertThat(ExpectedSlotsRules.resolve(PERSON, MONDAY, List.of(), List.of(), mustNotBeCalled)).isEmpty();
    }
}
