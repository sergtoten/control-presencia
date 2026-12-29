package software.ulpgc.presencia.application.domain.exception;

public final class NotAMember extends PresenceRuleViolation {
    public NotAMember() {
        super("Not a member of this organization");
    }
}
