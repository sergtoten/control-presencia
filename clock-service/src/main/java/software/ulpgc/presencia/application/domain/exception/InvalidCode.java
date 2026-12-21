package software.ulpgc.presencia.application.domain.exception;

public final class InvalidCode extends ClockRuleViolation {

    public InvalidCode() {
        super("Invalid or expired code");
    }
}
