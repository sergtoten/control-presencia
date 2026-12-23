package software.ulpgc.presencia.application.domain.exception;

public abstract sealed class ClockRuleViolation extends RuntimeException
        permits NotAMember, AlreadyClockedIn, NotClockedIn, InvalidCode, NotAllowedToRead, NotAllowedToGenerate {

    protected ClockRuleViolation(String message) {
        super(message);
    }
}
