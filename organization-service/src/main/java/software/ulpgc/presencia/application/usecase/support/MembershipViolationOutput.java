package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.exception.AdminLimitReached;
import software.ulpgc.presencia.application.domain.exception.AlreadyMember;
import software.ulpgc.presencia.application.domain.exception.LastAdmin;
import software.ulpgc.presencia.application.domain.exception.MembershipRuleViolation;
import software.ulpgc.presencia.application.domain.exception.NotAMember;
import software.ulpgc.presencia.application.domain.exception.NotAnAdmin;

import java.util.function.Supplier;

public final class MembershipViolationOutput {

    private MembershipViolationOutput() {
    }

    public static UseCase.Output guard(Supplier<UseCase.Output> action) {
        try {
            return action.get();
        } catch (MembershipRuleViolation violation) {
            return of(violation);
        }
    }

    public static UseCase.Output of(MembershipRuleViolation violation) {
        return UseCaseOutput.error(statusOf(violation), violation.getMessage());
    }

    private static int statusOf(MembershipRuleViolation violation) {
        return switch (violation) {
            case NotAnAdmin e -> 403;
            case NotAMember e -> 404;
            case AlreadyMember e -> 409;
            case AdminLimitReached e -> 409;
            case LastAdmin e -> 409;
        };
    }
}
