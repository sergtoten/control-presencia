package software.ulpgc.presencia;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.EmployeeStore;
import software.ulpgc.presencia.application.ports.persistence.UserDirectory;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.GetEmployeeUseCase;
import software.ulpgc.presencia.application.usecase.ListEmployeesUseCase;
import software.ulpgc.presencia.application.usecase.SaveEmployeeUseCase;
import software.ulpgc.presencia.infrastructure.adapters.JavalinInput;
import software.ulpgc.presencia.infrastructure.adapters.JavalinOutput;
import software.ulpgc.presencia.infrastructure.adapters.system.SystemClock;

import java.sql.SQLException;

public class Main {

    static void main() {
        Settings settings = Settings.fromEnvironment();
        Javalin.create(config -> {
            try {
                init(config, settings);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }).start(settings.port());
    }

    private static void init(JavalinConfig config, Settings settings) throws SQLException {
        EmployeeStore employees = Assembly.employeeStore(settings);
        UserDirectory users = Assembly.userDirectory(settings);
        MembershipDirectory memberships = Assembly.membershipDirectory(settings);
        EventPublisher events = Assembly.eventPublisher(settings.lakeDir());
        JavalinOutput output = Assembly.javalinOutput();
        Clock clock = new SystemClock();

        UseCase listEmployees = new ListEmployeesUseCase(memberships, users, employees);
        UseCase getEmployee = new GetEmployeeUseCase(memberships, users, employees);
        UseCase saveEmployee = new SaveEmployeeUseCase(clock, memberships, users, employees, events);

        routes(config, listEmployees, getEmployee, saveEmployee, output);
    }

    static void routes(JavalinConfig config, UseCase listEmployees, UseCase getEmployee,
                       UseCase saveEmployee, JavalinOutput output) {
        config.routes.get("/organizations/{organizationId}/employees", c -> execute(c, listEmployees, output));
        config.routes.get("/organizations/{organizationId}/employees/{personId}", c -> execute(c, getEmployee, output));
        config.routes.put("/organizations/{organizationId}/employees/{personId}", c -> execute(c, saveEmployee, output));
    }

    private static void execute(Context context, UseCase operation, JavalinOutput output) {
        output.write(context, operation.execute(new JavalinInput(context)));
    }
}
