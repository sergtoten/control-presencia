package software.ulpgc.presencia;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ScheduleAssignmentStore;
import software.ulpgc.presencia.application.ports.persistence.ScheduleExceptionStore;
import software.ulpgc.presencia.application.ports.persistence.ScheduleStore;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.AddExceptionUseCase;
import software.ulpgc.presencia.application.usecase.AssignScheduleUseCase;
import software.ulpgc.presencia.application.usecase.DefineScheduleUseCase;
import software.ulpgc.presencia.application.usecase.DeleteAssignmentUseCase;
import software.ulpgc.presencia.application.usecase.DeleteExceptionUseCase;
import software.ulpgc.presencia.application.usecase.ExpectedSlotsUseCase;
import software.ulpgc.presencia.application.usecase.ListAssignmentsUseCase;
import software.ulpgc.presencia.application.usecase.ListSchedulesUseCase;
import software.ulpgc.presencia.infrastructure.adapters.JavalinInput;
import software.ulpgc.presencia.infrastructure.adapters.JavalinOutput;
import software.ulpgc.presencia.infrastructure.adapters.deserializer.AssignmentsJsonDeserializer;
import software.ulpgc.presencia.infrastructure.adapters.deserializer.DaysJsonDeserializer;
import software.ulpgc.presencia.infrastructure.adapters.deserializer.SlotsJsonDeserializer;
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
        ScheduleStore schedules = Assembly.scheduleStore(settings);
        ScheduleAssignmentStore assignments = Assembly.assignmentStore(settings);
        ScheduleExceptionStore exceptions = Assembly.exceptionStore(settings);
        MembershipDirectory directory = Assembly.membershipDirectory(settings);
        EventPublisher events = Assembly.eventPublisher(settings.lakeDir());
        Clock clock = new SystemClock();

        UseCase defineSchedule = new DefineScheduleUseCase(clock, directory, schedules, events,
                new DaysJsonDeserializer(), new SlotsJsonDeserializer());
        UseCase listSchedules = new ListSchedulesUseCase(directory, schedules);
        UseCase assignSchedule = new AssignScheduleUseCase(clock, directory, schedules, assignments, events,
                new AssignmentsJsonDeserializer());
        UseCase addException = new AddExceptionUseCase(clock, directory, exceptions, events, new SlotsJsonDeserializer());
        UseCase deleteAssignment = new DeleteAssignmentUseCase(clock, directory, assignments, events);
        UseCase deleteException = new DeleteExceptionUseCase(clock, directory, exceptions, events);
        UseCase listAssignments = new ListAssignmentsUseCase(directory, assignments);
        UseCase expectedSlots = new ExpectedSlotsUseCase(directory, schedules, assignments, exceptions);

        routes(config, defineSchedule, listSchedules, assignSchedule, addException, deleteAssignment,
                deleteException, listAssignments, expectedSlots, Assembly.javalinOutput());
    }

    static void routes(JavalinConfig config, UseCase defineSchedule, UseCase listSchedules,
                       UseCase assignSchedule, UseCase addException, UseCase deleteAssignment,
                       UseCase deleteException, UseCase listAssignments, UseCase expectedSlots,
                       JavalinOutput output) {
        config.routes.post("/organizations/{organizationId}/schedules", c -> execute(c, defineSchedule, output));
        config.routes.get("/organizations/{organizationId}/schedules", c -> execute(c, listSchedules, output));
        config.routes.post("/organizations/{organizationId}/schedules/{scheduleId}/assignments", c -> execute(c, assignSchedule, output));
        config.routes.post("/organizations/{organizationId}/exceptions", c -> execute(c, addException, output));
        config.routes.delete("/organizations/{organizationId}/assignments/{assignmentId}", c -> execute(c, deleteAssignment, output));
        config.routes.delete("/organizations/{organizationId}/exceptions/{exceptionId}", c -> execute(c, deleteException, output));
        config.routes.get("/organizations/{organizationId}/people/{personId}/assignments", c -> execute(c, listAssignments, output));
        config.routes.get("/organizations/{organizationId}/people/{personId}/expected-slots", c -> execute(c, expectedSlots, output));
    }

    private static void execute(Context context, UseCase operation, JavalinOutput output) {
        output.write(context, operation.execute(new JavalinInput(context)));
    }
}
