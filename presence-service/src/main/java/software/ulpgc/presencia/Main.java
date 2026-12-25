package software.ulpgc.presencia;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.IncidentStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.DailyReportUseCase;
import software.ulpgc.presencia.application.usecase.ListIncidentsUseCase;
import software.ulpgc.presencia.application.usecase.PeriodReportUseCase;
import software.ulpgc.presencia.application.usecase.RegisterIncidentUseCase;
import software.ulpgc.presencia.application.usecase.support.DayReports;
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
        IncidentStore incidents = Assembly.incidentStore(settings);
        MembershipDirectory directory = Assembly.membershipDirectory(settings);
        EventPublisher events = Assembly.eventPublisher(settings.lakeDir());
        JavalinOutput output = Assembly.javalinOutput();
        Clock clock = new SystemClock();
        DayReports reports = new DayReports(clock, settings.zone(),
                Assembly.punchDirectory(settings), Assembly.expectedSlotsDirectory(settings));

        UseCase registerIncident = new RegisterIncidentUseCase(clock, settings.zone(), directory, incidents, events);
        UseCase listIncidents = new ListIncidentsUseCase(directory, incidents);
        UseCase dailyReport = new DailyReportUseCase(directory, reports);
        UseCase periodReport = new PeriodReportUseCase(directory, reports);

        routes(config, registerIncident, listIncidents, dailyReport, periodReport, output);
    }

    static void routes(JavalinConfig config, UseCase registerIncident, UseCase listIncidents,
                       UseCase dailyReport, UseCase periodReport, JavalinOutput output) {
        config.routes.post("/organizations/{organizationId}/people/{personId}/incidents", c -> execute(c, registerIncident, output));
        config.routes.get("/organizations/{organizationId}/people/{personId}/incidents", c -> execute(c, listIncidents, output));
        config.routes.get("/organizations/{organizationId}/people/{personId}/report", c -> execute(c, dailyReport, output));
        config.routes.get("/organizations/{organizationId}/people/{personId}/reports", c -> execute(c, periodReport, output));
    }

    private static void execute(Context context, UseCase operation, JavalinOutput output) {
        output.write(context, operation.execute(new JavalinInput(context)));
    }
}
