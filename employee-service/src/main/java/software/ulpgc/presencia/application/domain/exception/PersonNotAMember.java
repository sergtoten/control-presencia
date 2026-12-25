package software.ulpgc.presencia.application.domain.exception;

public final class PersonNotAMember extends EmployeeRuleViolation {
    public PersonNotAMember() {
        super("Person not a member of this organization");
    }
}
