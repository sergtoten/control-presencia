package software.ulpgc.presencia.application.domain.exception;

public final class NotAllowedToRegisterIncident extends PresenceRuleViolation {
    public NotAllowedToRegisterIncident() {
        super("Not allowed to register Incident");
    }
}
