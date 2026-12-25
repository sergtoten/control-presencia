package software.ulpgc.presencia;

import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.EmployeeStore;
import software.ulpgc.presencia.application.ports.persistence.UserDirectory;
import software.ulpgc.presencia.infrastructure.adapters.JavalinOutput;
import software.ulpgc.presencia.infrastructure.adapters.deserializer.MembersJsonDeserializer;
import software.ulpgc.presencia.infrastructure.adapters.deserializer.RoleJsonDeserializer;
import software.ulpgc.presencia.infrastructure.adapters.directory.HttpMembershipDirectory;
import software.ulpgc.presencia.infrastructure.adapters.event.DataLakeEventListener;
import software.ulpgc.presencia.infrastructure.adapters.event.SimpleEventPublisher;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlEmployeeStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlUserDirectory;
import software.ulpgc.presencia.infrastructure.adapters.serializer.EventJsonSerializer;
import software.ulpgc.presencia.infrastructure.adapters.serializer.ResponseSerializer;

import java.io.File;
import java.sql.SQLException;

final class Assembly {

    private Assembly() {
    }

    static EmployeeStore employeeStore(Settings settings) throws SQLException {
        return MySqlEmployeeStore.createWith(settings.dbUrl(), settings.dbUser(), settings.dbPassword());
    }

    static UserDirectory userDirectory(Settings settings) throws SQLException {
        return MySqlUserDirectory.createWith(settings.dbUrl(), settings.dbUser(), settings.dbPassword());
    }

    static MembershipDirectory membershipDirectory(Settings settings) {
        return new HttpMembershipDirectory(settings.organizationUrl(),
                new RoleJsonDeserializer(), new MembersJsonDeserializer());
    }

    static EventPublisher eventPublisher(File lakeDir) {
        SimpleEventPublisher events = new SimpleEventPublisher();
        events.subscribe(new DataLakeEventListener(new File(lakeDir, "employee"), new EventJsonSerializer()));
        return events;
    }

    static JavalinOutput javalinOutput() {
        return new JavalinOutput(new ResponseSerializer());
    }
}
