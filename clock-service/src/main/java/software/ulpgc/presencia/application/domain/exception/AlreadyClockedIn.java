package software.ulpgc.presencia.application.domain.exception;

public final class AlreadyClockedIn extends ClockRuleViolation {

    public AlreadyClockedIn() {
        super("Already clocked in");
    }
}
