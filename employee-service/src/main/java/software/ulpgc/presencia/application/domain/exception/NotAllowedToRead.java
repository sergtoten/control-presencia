package software.ulpgc.presencia.application.domain.exception;

public final class NotAllowedToRead extends EmployeeRuleViolation {
    public NotAllowedToRead() {
        super("Not allowed to read");
    }
}
