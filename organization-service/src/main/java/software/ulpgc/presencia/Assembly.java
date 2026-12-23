package software.ulpgc.presencia;

import software.ulpgc.presencia.infrastructure.adapters.JavalinOutput;
import software.ulpgc.presencia.infrastructure.adapters.serializer.EventJsonSerializer;
import software.ulpgc.presencia.infrastructure.adapters.serializer.ResponseSerializer;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.MembershipStore;
import software.ulpgc.presencia.application.ports.persistence.OrganizationStore;
import software.ulpgc.presencia.application.ports.persistence.UserDirectory;
import software.ulpgc.presencia.infrastructure.adapters.event.DataLakeEventListener;
import software.ulpgc.presencia.infrastructure.adapters.event.SimpleEventPublisher;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlMembershipStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlOrganizationStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlUserDirectory;

import java.io.File;
import java.sql.SQLException;

final class Assembly {

    private Assembly() {
    }

    static OrganizationStore organizationStore(Settings settings) throws SQLException {
        return MySqlOrganizationStore.createWith(settings.dbUrl(), settings.dbUser(), settings.dbPassword());
    }

    static MembershipStore membershipStore(Settings settings) throws SQLException {
        return MySqlMembershipStore.createWith(settings.dbUrl(), settings.dbUser(), settings.dbPassword());
    }

    static UserDirectory userDirectory(Settings settings) throws SQLException {
        return MySqlUserDirectory.createWith(settings.dbUrl(), settings.dbUser(), settings.dbPassword());
    }

    static EventPublisher eventPublisher(File lakeDir) {
        SimpleEventPublisher events = new SimpleEventPublisher();
        events.subscribe(new DataLakeEventListener(new File(lakeDir, "organization"), new EventJsonSerializer()));
        return events;
    }

    static JavalinOutput javalinOutput() {
        return new JavalinOutput(new ResponseSerializer());
    }
}
