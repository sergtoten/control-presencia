package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.Employee;
import software.ulpgc.presencia.application.usecase.support.RequiredInput;

import java.time.LocalDate;
import java.util.Optional;

public record EmployeeForm(
        Optional<String> organizationId,
        Optional<String> personId,
        Optional<String> position,
        Optional<Optional<String>> employeeNumber,
        Optional<String> workplace,
        Optional<String> contractType,
        Optional<LocalDate> hireDate
) {

    public static EmployeeForm from(UseCase.Input input) {
        return new EmployeeForm(
                OrganizationIdReader.from(input),
                PersonIdReader.from(input),
                PositionReader.from(input),
                EmployeeNumberReader.optionalFrom(input),
                WorkplaceReader.from(input),
                ContractTypeReader.from(input),
                HireDateReader.from(input));
    }

    public RequiredInput.Field[] fields() {
        return new RequiredInput.Field[]{
                RequiredInput.field("organization id", organizationId),
                RequiredInput.field("person id", personId),
                RequiredInput.field("position", position),
                RequiredInput.field("employee number", employeeNumber),
                RequiredInput.field("workplace", workplace),
                RequiredInput.field("contract type", contractType),
                RequiredInput.field("hire date", hireDate)
        };
    }

    public Optional<String> typedNumber() {
        return employeeNumber.orElseThrow();
    }

    public Employee draft() {
        return new Employee(personId.orElseThrow(), organizationId.orElseThrow(), position.orElseThrow(), null,
                workplace.orElseThrow(), contractType.orElseThrow(), hireDate.orElseThrow());
    }
}
