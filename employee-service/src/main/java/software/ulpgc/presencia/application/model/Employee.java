package software.ulpgc.presencia.application.model;

import java.time.LocalDate;
import java.util.UUID;

public record Employee(
        String personId,
        String organizationId,
        String position,
        String employeeNumber,
        String workplace,
        String contractType,
        LocalDate hireDate
)  {}
