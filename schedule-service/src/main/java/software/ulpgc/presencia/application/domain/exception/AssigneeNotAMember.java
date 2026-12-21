package software.ulpgc.presencia.application.domain.exception;

public final class AssigneeNotAMember extends ScheduleRuleViolation {

    public AssigneeNotAMember() {
        super("Assignee is not a member");
    }
}
