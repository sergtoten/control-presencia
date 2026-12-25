package software.ulpgc.presencia;

import software.ulpgc.presencia.application.ports.directory.ExpectedSlotsDirectory;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;
import software.ulpgc.presencia.application.ports.directory.PunchDirectory;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.IncidentStore;
import software.ulpgc.presencia.infrastructure.adapters.JavalinOutput;
import software.ulpgc.presencia.infrastructure.adapters.deserializer.PunchJsonDeserializer;
import software.ulpgc.presencia.infrastructure.adapters.deserializer.RoleJsonDeserializer;
import software.ulpgc.presencia.infrastructure.adapters.deserializer.SlotJsonDeserializer;
import software.ulpgc.presencia.infrastructure.adapters.directory.HttpExpectedSlotsDirectory;
import software.ulpgc.presencia.infrastructure.adapters.directory.HttpMembershipDirectory;
import software.ulpgc.presencia.infrastructure.adapters.directory.HttpPunchDirectory;
import software.ulpgc.presencia.infrastructure.adapters.event.DataLakeEventListener;
import software.ulpgc.presencia.infrastructure.adapters.event.SimpleEventPublisher;
import software.ulpgc.presencia.infrastructure.adapters.persistence.MySqlIncidentStore;
import software.ulpgc.presencia.infrastructure.adapters.serializer.EventJsonSerializer;
import software.ulpgc.presencia.infrastructure.adapters.serializer.ResponseSerializer;

import java.io.File;
import java.sql.SQLException;

final class Assembly {

    private Assembly() {
    }

    static IncidentStore incidentStore(Settings settings) throws SQLException {
        return MySqlIncidentStore.create(settings.dbUrl(), settings.dbUser(), settings.dbPassword());
    }

    static MembershipDirectory membershipDirectory(Settings settings) {
        return new HttpMembershipDirectory(settings.organizationUrl(), new RoleJsonDeserializer());
    }

    static PunchDirectory punchDirectory(Settings settings) {
        return new HttpPunchDirectory(settings.clockUrl(), new PunchJsonDeserializer());
    }

    static ExpectedSlotsDirectory expectedSlotsDirectory(Settings settings) {
        return new HttpExpectedSlotsDirectory(settings.scheduleUrl(), new SlotJsonDeserializer());
    }

    static EventPublisher eventPublisher(File lakeDir) {
        SimpleEventPublisher events = new SimpleEventPublisher();
        events.subscribe(new DataLakeEventListener(new File(lakeDir, "presence"), new EventJsonSerializer()));
        return events;
    }

    static JavalinOutput javalinOutput() {
        return new JavalinOutput(new ResponseSerializer());
    }
}
