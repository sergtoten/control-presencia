package software.ulpgc.presencia.application.domain.exception;

public final class NotAMember extends ClockRuleViolation {

    public NotAMember() {
        super("Not a member");
    }
}
