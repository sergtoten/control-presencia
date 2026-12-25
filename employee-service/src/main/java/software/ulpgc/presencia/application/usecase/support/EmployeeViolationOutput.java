package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.exception.EmployeeRuleViolation;
import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAllowedToRead;
import software.ulpgc.presencia.application.domain.exception.NotAnAdmin;
import software.ulpgc.presencia.application.domain.exception.PersonNotAMember;

import java.util.function.Supplier;

public final class EmployeeViolationOutput {

    private EmployeeViolationOutput() {
    }

    public static UseCase.Output guard(Supplier<UseCase.Output> action) {
        try {
            return action.get();
        } catch (EmployeeRuleViolation violation) {
            return UseCaseOutput.error(statusOf(violation), violation.getMessage());
        }
    }

    private static int statusOf(EmployeeRuleViolation violation) {
        return switch (violation) {
            case NotAMember e -> 403;
            case NotAnAdmin e -> 403;
            case NotAllowedToRead e -> 403;
            case PersonNotAMember e -> 404;
            default -> throw violation;
        };
    }
}
