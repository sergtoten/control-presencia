package software.ulpgc.presencia;

import software.ulpgc.presencia.infrastructure.adapters.JavalinOutput;
import software.ulpgc.presencia.infrastructure.adapters.serializer.EventJsonSerializer;
import software.ulpgc.presencia.infrastructure.adapters.serializer.ResponseSerializer;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.UserStore;
import software.ulpgc.presencia.infrastructure.adapters.event.DataLakeEventListener;
import software.ulpgc.presencia.infrastructure.adapters.event.SimpleEventPublisher;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlUserStore;

import java.io.File;
import java.sql.SQLException;

final class Assembly {

    private Assembly() {
    }

    static UserStore userStore(Settings settings) throws SQLException {
        return MySqlUserStore.createWith(settings.dbUrl(), settings.dbUser(), settings.dbPassword());
    }

    static EventPublisher eventPublisher(File lakeDir) {
        SimpleEventPublisher events = new SimpleEventPublisher();
        events.subscribe(new DataLakeEventListener(new File(lakeDir, "register"), new EventJsonSerializer()));
        return events;
    }

    static JavalinOutput javalinOutput() {
        return new JavalinOutput(new ResponseSerializer());
    }
}
