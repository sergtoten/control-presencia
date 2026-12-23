package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.exception.AlreadyClockedIn;
import software.ulpgc.presencia.application.domain.exception.ClockRuleViolation;
import software.ulpgc.presencia.application.domain.exception.InvalidCode;
import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAllowedToGenerate;
import software.ulpgc.presencia.application.domain.exception.NotAllowedToRead;
import software.ulpgc.presencia.application.domain.exception.NotClockedIn;

import java.util.function.Supplier;

public final class ClockViolationOutput {

    private ClockViolationOutput() {
    }

    public static UseCase.Output guard(Supplier<UseCase.Output> action) {
        try {
            return action.get();
        } catch (ClockRuleViolation violation) {
            return of(violation);
        }
    }

    public static UseCase.Output of(ClockRuleViolation violation) {
        return UseCaseOutput.error(statusOf(violation), violation.getMessage());
    }

    private static int statusOf(ClockRuleViolation violation) {
        return switch (violation) {
            case NotAMember e -> 403;
            case NotAllowedToRead e -> 403;
            case NotAllowedToGenerate e -> 403;
            case InvalidCode e -> 400;
            case AlreadyClockedIn e -> 409;
            case NotClockedIn e -> 409;
        };
    }
}
