package software.ulpgc.presencia;

import software.ulpgc.presencia.infrastructure.adapters.deserializer.RoleJsonDeserializer;
import software.ulpgc.presencia.infrastructure.adapters.JavalinOutput;
import software.ulpgc.presencia.infrastructure.adapters.serializer.EventJsonSerializer;
import software.ulpgc.presencia.infrastructure.adapters.serializer.ResponseSerializer;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ScheduleAssignmentStore;
import software.ulpgc.presencia.application.ports.persistence.ScheduleExceptionStore;
import software.ulpgc.presencia.application.ports.persistence.ScheduleStore;
import software.ulpgc.presencia.infrastructure.adapters.directory.HttpMembershipDirectory;
import software.ulpgc.presencia.infrastructure.adapters.event.DataLakeEventListener;
import software.ulpgc.presencia.infrastructure.adapters.event.SimpleEventPublisher;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlScheduleAssignmentStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlScheduleExceptionStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlScheduleStore;

import java.io.File;
import java.sql.SQLException;

final class Assembly {

    private Assembly() {
    }

    static ScheduleStore scheduleStore(Settings settings) throws SQLException {
        return MySqlScheduleStore.createWith(settings.dbUrl(), settings.dbUser(), settings.dbPassword());
    }

    static ScheduleAssignmentStore assignmentStore(Settings settings) throws SQLException {
        return MySqlScheduleAssignmentStore.createWith(settings.dbUrl(), settings.dbUser(), settings.dbPassword());
    }

    static ScheduleExceptionStore exceptionStore(Settings settings) throws SQLException {
        return MySqlScheduleExceptionStore.createWith(settings.dbUrl(), settings.dbUser(), settings.dbPassword());
    }

    static MembershipDirectory membershipDirectory(Settings settings) {
        return new HttpMembershipDirectory(settings.organizationUrl(), new RoleJsonDeserializer());
    }

    static EventPublisher eventPublisher(File lakeDir) {
        SimpleEventPublisher events = new SimpleEventPublisher();
        events.subscribe(new DataLakeEventListener(new File(lakeDir, "schedule"), new EventJsonSerializer()));
        return events;
    }

    static JavalinOutput javalinOutput() {
        return new JavalinOutput(new ResponseSerializer());
    }
}
