package software.ulpgc.presencia;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.domain.rules.MartProjection;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.persistence.AnalyticsStore;
import software.ulpgc.presencia.application.usecase.GetAnalyticsUseCase;
import software.ulpgc.presencia.application.usecase.MartProjector;
import software.ulpgc.presencia.infrastructure.adapters.JavalinInput;
import software.ulpgc.presencia.infrastructure.adapters.JavalinOutput;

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
        AnalyticsStore store = Assembly.analyticsStore(settings);
        MembershipDirectory directory = Assembly.membershipDirectory(settings);
        MartProjector projector = new MartProjector(Assembly.eventLog(settings), store, new MartProjection(settings.zone()));
        UseCase getAnalytics = new GetAnalyticsUseCase(directory, projector, store);
        routes(config, getAnalytics, Assembly.javalinOutput());
    }

    static void routes(JavalinConfig config, UseCase getAnalytics, JavalinOutput output) {
        config.routes.get("/organizations/{organizationId}/analytics",
                c -> output.write(c, getAnalytics.execute(new JavalinInput(c))));
    }
}
