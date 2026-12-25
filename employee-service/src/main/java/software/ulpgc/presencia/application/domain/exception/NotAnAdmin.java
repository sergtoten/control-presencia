package software.ulpgc.presencia.application.domain.exception;

public final class NotAnAdmin extends EmployeeRuleViolation {
    public NotAnAdmin() {
        super("Not an admin");
    }
}
