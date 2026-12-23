package software.ulpgc.presencia;

import software.ulpgc.presencia.infrastructure.adapters.JavalinOutput;
import software.ulpgc.presencia.infrastructure.adapters.serializer.EventJsonSerializer;
import software.ulpgc.presencia.infrastructure.adapters.serializer.ResponseSerializer;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.CredentialStore;
import software.ulpgc.presencia.application.ports.persistence.SessionStore;
import software.ulpgc.presencia.application.ports.persistence.UserDirectory;
import software.ulpgc.presencia.infrastructure.adapters.event.DataLakeEventListener;
import software.ulpgc.presencia.infrastructure.adapters.event.SimpleEventPublisher;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlCredentialStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlSessionStore;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlUserDirectory;

import java.io.File;
import java.sql.SQLException;

final class Assembly {

    private Assembly() {
    }

    static UserDirectory userDirectory(Settings settings) throws SQLException {
        return MySqlUserDirectory.createWith(settings.dbUrl(), settings.dbUser(), settings.dbPassword());
    }

    static CredentialStore credentialStore(Settings settings) throws SQLException {
        return MySqlCredentialStore.createWith(settings.dbUrl(), settings.dbUser(), settings.dbPassword());
    }

    static SessionStore sessionStore(Settings settings) throws SQLException {
        return MySqlSessionStore.createWith(settings.dbUrl(), settings.dbUser(), settings.dbPassword());
    }

    static EventPublisher eventPublisher(File lakeDir) {
        SimpleEventPublisher events = new SimpleEventPublisher();
        events.subscribe(new DataLakeEventListener(new File(lakeDir, "login"), new EventJsonSerializer()));
        return events;
    }

    static JavalinOutput javalinOutput() {
        return new JavalinOutput(new ResponseSerializer());
    }
}
