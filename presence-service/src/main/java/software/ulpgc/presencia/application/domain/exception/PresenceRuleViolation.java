package software.ulpgc.presencia.application.domain.exception;

public sealed class PresenceRuleViolation extends RuntimeException permits NotAMember, NotAllowedToRead, NotAllowedToRegisterIncident,
    PersonNotAMember, FutureIncidentDate
{
    public PresenceRuleViolation(String message) {
        super(message);
    }
}
