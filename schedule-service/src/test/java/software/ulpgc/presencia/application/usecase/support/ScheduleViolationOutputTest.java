package software.ulpgc.presencia.application.usecase.support;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.domain.exception.AssigneeNotAMember;
import software.ulpgc.presencia.application.domain.exception.AssignmentOverlap;
import software.ulpgc.presencia.application.domain.exception.AssignmentTypeMismatch;
import software.ulpgc.presencia.application.domain.exception.DuplicateScheduleName;
import software.ulpgc.presencia.application.domain.exception.InvalidSlots;
import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAllowedToRead;
import software.ulpgc.presencia.application.domain.exception.NotAnAdmin;
import software.ulpgc.presencia.application.domain.exception.ScheduleNotFound;
import software.ulpgc.presencia.application.domain.exception.ScheduleRuleViolation;
import software.ulpgc.presencia.application.domain.exception.ShiftNotInSchedule;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ScheduleViolationOutputTest {

    @Test
    void mapsEachViolationToItsStatus() {
        Map<ScheduleRuleViolation, Integer> expected = new LinkedHashMap<>();
        expected.put(new NotAnAdmin(), 403);
        expected.put(new NotAllowedToRead(), 403);
        expected.put(new NotAMember(), 403);
        expected.put(new AssigneeNotAMember(), 404);
        expected.put(new ScheduleNotFound(), 404);
        expected.put(new InvalidSlots(), 400);
        expected.put(new ShiftNotInSchedule(), 400);
        expected.put(new AssignmentTypeMismatch(), 400);
        expected.put(new AssignmentOverlap(), 409);
        expected.put(new DuplicateScheduleName(), 409);
        expected.forEach((violation, status) ->
                assertThat(ScheduleViolationOutput.of(violation).status()).as(violation.getClass().getSimpleName()).isEqualTo(status));
    }

    @Test
    void guardTurnsAViolationIntoAResponse() {
        assertThat(ScheduleViolationOutput.guard(() -> { throw new InvalidSlots(); }).status()).isEqualTo(400);
    }

    @Test
    void guardLetsASuccessfulResponseThrough() {
        assertThat(ScheduleViolationOutput.guard(() -> UseCaseOutput.body(201, "ok")).status()).isEqualTo(201);
    }
}
