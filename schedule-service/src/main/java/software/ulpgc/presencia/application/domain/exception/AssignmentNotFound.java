package software.ulpgc.presencia.application.domain.exception;

public final class AssignmentNotFound extends ScheduleRuleViolation {

    public AssignmentNotFound() {
        super("Assignment not found");
    }
}
