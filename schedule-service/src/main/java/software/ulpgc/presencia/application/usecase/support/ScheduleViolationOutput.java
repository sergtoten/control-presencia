package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.exception.AssigneeNotAMember;
import software.ulpgc.presencia.application.domain.exception.AssignmentNotFound;
import software.ulpgc.presencia.application.domain.exception.AssignmentOverlap;
import software.ulpgc.presencia.application.domain.exception.AssignmentTypeMismatch;
import software.ulpgc.presencia.application.domain.exception.DuplicateScheduleName;
import software.ulpgc.presencia.application.domain.exception.ExceptionNotFound;
import software.ulpgc.presencia.application.domain.exception.InvalidSlots;
import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAllowedToRead;
import software.ulpgc.presencia.application.domain.exception.NotAnAdmin;
import software.ulpgc.presencia.application.domain.exception.ScheduleNotFound;
import software.ulpgc.presencia.application.domain.exception.ScheduleRuleViolation;
import software.ulpgc.presencia.application.domain.exception.ShiftNotInSchedule;

import java.util.function.Supplier;

public final class ScheduleViolationOutput {

    private ScheduleViolationOutput() {
    }

    public static UseCase.Output guard(Supplier<UseCase.Output> action) {
        try {
            return action.get();
        } catch (ScheduleRuleViolation violation) {
            return of(violation);
        }
    }

    public static UseCase.Output of(ScheduleRuleViolation violation) {
        return UseCaseOutput.error(statusOf(violation), violation.getMessage());
    }

    private static int statusOf(ScheduleRuleViolation violation) {
        return switch (violation) {
            case NotAnAdmin e -> 403;
            case NotAllowedToRead e -> 403;
            case NotAMember e -> 403;
            case AssigneeNotAMember e -> 404;
            case ScheduleNotFound e -> 404;
            case AssignmentNotFound e -> 404;
            case ExceptionNotFound e -> 404;
            case InvalidSlots e -> 400;
            case ShiftNotInSchedule e -> 400;
            case AssignmentTypeMismatch e -> 400;
            case AssignmentOverlap e -> 409;
            case DuplicateScheduleName e -> 409;
        };
    }
}
