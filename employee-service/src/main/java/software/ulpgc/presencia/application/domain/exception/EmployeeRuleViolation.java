package software.ulpgc.presencia.application.domain.exception;

public sealed class EmployeeRuleViolation extends RuntimeException
        permits NotAMember, NotAnAdmin, NotAllowedToRead, PersonNotAMember {

    public EmployeeRuleViolation(String message) {
        super(message);
    }
}
