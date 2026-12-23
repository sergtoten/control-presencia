package software.ulpgc.presencia.application.domain.exception;

public final class NotAllowedToGenerate extends ClockRuleViolation {
    public NotAllowedToGenerate() {
        super("Not allowed to generate a code");
    }
}
