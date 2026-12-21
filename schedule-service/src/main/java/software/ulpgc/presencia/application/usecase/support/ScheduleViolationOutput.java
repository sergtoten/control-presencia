package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.exception.AssignmentOverlap;
import software.ulpgc.presencia.application.domain.exception.AssignmentTypeMismatch;
import software.ulpgc.presencia.application.domain.exception.DuplicateScheduleName;
import software.ulpgc.presencia.application.domain.exception.InvalidSlots;
import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAnAdmin;
import software.ulpgc.presencia.application.domain.exception.ScheduleNotFound;
import software.ulpgc.presencia.application.domain.exception.ScheduleRuleViolation;
import software.ulpgc.presencia.application.domain.exception.ShiftNotInSchedule;

public final class ScheduleViolationOutput {

    private ScheduleViolationOutput() {
    }

    public static UseCase.Output of(ScheduleRuleViolation violation) {
        return UseCaseOutput.error(statusOf(violation), violation.getMessage());
    }

    private static int statusOf(ScheduleRuleViolation violation) {
        return switch (violation) {
            case NotAnAdmin e -> 403;
            case NotAMember e -> 403;
            case ScheduleNotFound e -> 404;
            case InvalidSlots e -> 400;
            case ShiftNotInSchedule e -> 400;
            case AssignmentTypeMismatch e -> 400;
            case AssignmentOverlap e -> 409;
            case DuplicateScheduleName e -> 409;
        };
    }
}
