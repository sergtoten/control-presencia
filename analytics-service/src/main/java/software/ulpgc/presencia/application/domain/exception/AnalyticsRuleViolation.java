package software.ulpgc.presencia.application.domain.exception;

public sealed class AnalyticsRuleViolation extends RuntimeException permits NotAMember, NotAllowedToRead {

    AnalyticsRuleViolation(String message) {
        super(message);
    }
}
