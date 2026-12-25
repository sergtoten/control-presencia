package software.ulpgc.presencia;

import software.ulpgc.presencia.application.ports.EventLog;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.persistence.AnalyticsStore;
import software.ulpgc.presencia.infrastructure.adapters.JavalinOutput;
import software.ulpgc.presencia.infrastructure.adapters.deserializer.RoleJsonDeserializer;
import software.ulpgc.presencia.infrastructure.adapters.directory.HttpMembershipDirectory;
import software.ulpgc.presencia.infrastructure.adapters.lake.FileEventLog;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlAnalyticsStore;
import software.ulpgc.presencia.infrastructure.adapters.serializer.ResponseSerializer;

import java.sql.SQLException;

final class Assembly {

    private Assembly() {
    }

    static AnalyticsStore analyticsStore(Settings settings) throws SQLException {
        return MySqlAnalyticsStore.create(settings.dbUrl(), settings.dbUser(), settings.dbPassword());
    }

    static MembershipDirectory membershipDirectory(Settings settings) {
        return new HttpMembershipDirectory(settings.organizationUrl(), new RoleJsonDeserializer());
    }

    static EventLog eventLog(Settings settings) {
        return new FileEventLog(settings.lakeDir());
    }

    static JavalinOutput javalinOutput() {
        return new JavalinOutput(new ResponseSerializer());
    }
}
