package software.ulpgc.presencia.application.domain.exception;

public final class FutureIncidentDate extends PresenceRuleViolation {
    public FutureIncidentDate() {
        super("Future incident date");
    }
}
