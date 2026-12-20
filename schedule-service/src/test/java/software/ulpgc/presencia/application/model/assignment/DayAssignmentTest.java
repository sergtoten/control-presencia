package software.ulpgc.presencia.application.model.assignment;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class DayAssignmentTest {

    private final LocalDate date = LocalDate.of(2026, 12, 21);
    private final DayAssignment assignment = DayAssignment.create("org-1", "person-1", "schedule-1", date, "night");

    @Test
    void coversOnlyItsOwnDate() {
        assertThat(assignment.covers(date)).isTrue();
        assertThat(assignment.covers(date.plusDays(1))).isFalse();
    }

    @Test
    void overlapsARangeThatIncludesItsDate() {
        assertThat(assignment.overlaps(date.minusDays(1), date.plusDays(1))).isTrue();
    }

    @Test
    void doesNotOverlapARangeThatExcludesItsDate() {
        assertThat(assignment.overlaps(date.plusDays(1), date.plusDays(5))).isFalse();
    }
}
