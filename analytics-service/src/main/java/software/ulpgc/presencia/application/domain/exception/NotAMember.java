package software.ulpgc.presencia.application.domain.exception;

public final class NotAMember extends AnalyticsRuleViolation {

    public NotAMember() {
        super("Not a member");
    }
}
