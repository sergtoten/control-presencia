package software.ulpgc.presencia.application.domain.exception;

public final class NotClockedIn extends ClockRuleViolation {

    public NotClockedIn() {
        super("Not clocked in");
    }
}
