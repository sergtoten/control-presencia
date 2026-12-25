package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.exception.FutureIncidentDate;
import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAllowedToRead;
import software.ulpgc.presencia.application.domain.exception.NotAllowedToRegisterIncident;
import software.ulpgc.presencia.application.domain.exception.PersonNotAMember;
import software.ulpgc.presencia.application.domain.exception.PresenceRuleViolation;

import java.util.function.Supplier;

public final class PresenceViolationOutput {

    private PresenceViolationOutput() {
    }

    public static UseCase.Output guard(Supplier<UseCase.Output> action) {
        try {
            return action.get();
        } catch (PresenceRuleViolation violation) {
            return UseCaseOutput.error(statusOf(violation), violation.getMessage());
        }
    }

    private static int statusOf(PresenceRuleViolation violation) {
        return switch (violation) {
            case NotAMember e -> 403;
            case NotAllowedToRead e -> 403;
            case NotAllowedToRegisterIncident e -> 403;
            case PersonNotAMember e -> 404;
            case FutureIncidentDate e -> 400;
            default -> throw violation;
        };
    }
}
