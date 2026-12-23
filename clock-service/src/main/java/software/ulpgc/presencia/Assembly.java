package software.ulpgc.presencia;

import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.ClockCodeStore;
import software.ulpgc.presencia.application.ports.persistence.PunchStore;
import software.ulpgc.presencia.infrastructure.adapters.JavalinOutput;
import software.ulpgc.presencia.infrastructure.adapters.deserializer.RoleJsonDeserializer;
import software.ulpgc.presencia.infrastructure.adapters.directory.HttpMembershipDirectory;
import software.ulpgc.presencia.infrastructure.adapters.event.DataLakeEventListener;
import software.ulpgc.presencia.infrastructure.adapters.event.SimpleEventPublisher;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlClockCodeStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlPunchStore;
import software.ulpgc.presencia.infrastructure.adapters.serializer.EventJsonSerializer;
import software.ulpgc.presencia.infrastructure.adapters.serializer.ResponseSerializer;

import java.io.File;
import java.sql.SQLException;

final class Assembly {

    private Assembly() {
    }

    static PunchStore punchStore(Settings settings) throws SQLException {
        return MySqlPunchStore.create(settings.dbUrl(), settings.dbUser(), settings.dbPassword());
    }

    static ClockCodeStore clockCodeStore(Settings settings) throws SQLException {
        return MySqlClockCodeStore.create(settings.dbUrl(), settings.dbUser(), settings.dbPassword());
    }

    static MembershipDirectory membershipDirectory(Settings settings) {
        return new HttpMembershipDirectory(settings.organizationUrl(), new RoleJsonDeserializer());
    }

    static EventPublisher eventPublisher(File lakeDir) {
        SimpleEventPublisher events = new SimpleEventPublisher();
        events.subscribe(new DataLakeEventListener(new File(lakeDir, "clock"), new EventJsonSerializer()));
        return events;
    }

    static JavalinOutput javalinOutput() {
        return new JavalinOutput(new ResponseSerializer());
    }
}
