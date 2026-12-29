package software.ulpgc.presencia.application.domain.exception;

public abstract sealed class ScheduleRuleViolation extends RuntimeException
        permits NotAnAdmin, NotAMember, ScheduleNotFound, InvalidSlots, ShiftNotInSchedule,
                AssignmentTypeMismatch, AssignmentOverlap, DuplicateScheduleName, AssigneeNotAMember,
                AssignmentNotFound, ExceptionNotFound, NotAllowedToRead {

    protected ScheduleRuleViolation(String message) {
        super(message);
    }
}
