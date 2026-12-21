package software.ulpgc.presencia.application.domain.exception;

public final class ExceptionNotFound extends ScheduleRuleViolation {

    public ExceptionNotFound() {
        super("Exception not found");
    }
}
