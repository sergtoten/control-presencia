package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.exception.AnalyticsRuleViolation;

import java.util.function.Supplier;

public final class AnalyticsViolationOutput {

    private AnalyticsViolationOutput() {
    }

    public static UseCase.Output guard(Supplier<UseCase.Output> action) {
        try {
            return action.get();
        } catch (AnalyticsRuleViolation violation) {
            return UseCaseOutput.error(403, violation.getMessage());
        }
    }
}
