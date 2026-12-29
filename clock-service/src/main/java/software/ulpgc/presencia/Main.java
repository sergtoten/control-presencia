package software.ulpgc.presencia;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ClockCodeStore;
import software.ulpgc.presencia.application.ports.persistence.PunchStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.ports.system.CodeGenerator;
import software.ulpgc.presencia.application.usecase.CurrentStatusUseCase;
import software.ulpgc.presencia.application.usecase.GenerateClockCodeUseCase;
import software.ulpgc.presencia.application.usecase.ListPunchesUseCase;
import software.ulpgc.presencia.application.usecase.RecordClockUseCase;
import software.ulpgc.presencia.infrastructure.adapters.JavalinInput;
import software.ulpgc.presencia.infrastructure.adapters.JavalinOutput;
import software.ulpgc.presencia.infrastructure.adapters.system.SystemClock;
import software.ulpgc.presencia.infrastructure.adapters.system.SystemCodeGenerator;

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
        PunchStore punches = Assembly.punchStore(settings);
        ClockCodeStore codes = Assembly.clockCodeStore(settings);
        MembershipDirectory directory = Assembly.membershipDirectory(settings);
        EventPublisher events = Assembly.eventPublisher(settings.lakeDir());
        JavalinOutput output = Assembly.javalinOutput();
        Clock clock = new SystemClock();
        CodeGenerator generator = new SystemCodeGenerator();

        UseCase generateClockCode = new GenerateClockCodeUseCase(clock, directory, codes, generator, events);
        UseCase recordClock = new RecordClockUseCase(clock, directory, codes, punches, events);
        UseCase currentStatus = new CurrentStatusUseCase(directory, punches);
        UseCase listPunches = new ListPunchesUseCase(settings.zone(), directory, punches);

        routes(config, generateClockCode, recordClock, currentStatus, listPunches, output);
    }

    static void routes(JavalinConfig config, UseCase generateClockCode, UseCase recordClock,
                       UseCase currentStatus, UseCase listPunches, JavalinOutput output) {
        config.routes.post("/organizations/{organizationId}/codes", c -> execute(c, generateClockCode, output));
        config.routes.post("/organizations/{organizationId}/punches", c -> execute(c, recordClock, output));
        config.routes.get("/organizations/{organizationId}/people/{personId}/status", c -> execute(c, currentStatus, output));
        config.routes.get("/organizations/{organizationId}/people/{personId}/punches", c -> execute(c, listPunches, output));
    }

    private static void execute(Context context, UseCase operation, JavalinOutput output) {
        output.write(context, operation.execute(new JavalinInput(context)));
    }
}
