package software.ulpgc.presencia.infrastructure.adapters.event;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presencia.application.model.event.LoggedIn;
import software.ulpgc.presencia.application.model.event.LoggedOut;
import software.ulpgc.presencia.application.model.event.LoginEvent;
import software.ulpgc.presencia.application.model.event.LoginFailed;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DataLakeEventListenerTest {

    @TempDir
    Path lakeDir;

    private DataLakeEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new DataLakeEventListener(lakeDir.toFile(), new software.ulpgc.presencia.infrastructure.adapters.serializer.EventJsonSerializer());
    }

    @Test
    void writesEventAsJsonLine() throws IOException {
        listener.on(new LoggedIn("event-1", Instant.parse("2026-12-14T10:00:00Z"), "person-1"));

        List<String> lines = Files.readAllLines(lakeDir.resolve("2026-12-14.jsonl"));
        assertThat(lines).hasSize(1);
        JsonObject json = JsonParser.parseString(lines.getFirst()).getAsJsonObject();
        assertThat(json.get("eventId").getAsString()).isEqualTo("event-1");
        assertThat(json.get("occurredAt").getAsString()).isEqualTo("2026-12-14T10:00:00Z");
        assertThat(json.get("source").getAsString()).isEqualTo("login-service");
        assertThat(json.get("type").getAsString()).isEqualTo("LoggedIn");
        assertThat(json.get("personId").getAsString()).isEqualTo("person-1");
    }

    @Test
    void writesTheTypeOfEachLoginEvent() throws IOException {
        listener.on(new LoggedIn("event-1", Instant.parse("2026-12-14T10:00:00Z"), "person-1"));
        listener.on(new LoginFailed("event-2", Instant.parse("2026-12-14T10:01:00Z"), "person-1"));
        listener.on(new LoggedOut("event-3", Instant.parse("2026-12-14T10:02:00Z"), "person-1"));

        List<String> lines = Files.readAllLines(lakeDir.resolve("2026-12-14.jsonl"));
        assertThat(lines).hasSize(3);
        assertThat(lines.get(0)).contains("\"type\":\"LoggedIn\"");
        assertThat(lines.get(1)).contains("\"type\":\"LoginFailed\"");
        assertThat(lines.get(2)).contains("\"type\":\"LoggedOut\"");
    }

    @Test
    void writesOnlyNonSensitiveFields() throws IOException {
        listener.on(event("event-1", "2026-12-14T10:00:00Z"));

        JsonObject json = JsonParser.parseString(Files.readAllLines(lakeDir.resolve("2026-12-14.jsonl")).getFirst()).getAsJsonObject();
        assertThat(json.keySet()).containsExactlyInAnyOrder("eventId", "occurredAt", "source", "type", "personId");
    }

    @Test
    void writesEventsOfDifferentDaysToDifferentFiles() {
        listener.on(event("event-1", "2026-12-14T23:59:59Z"));
        listener.on(event("event-2", "2026-12-15T00:00:01Z"));

        assertThat(lakeDir.resolve("2026-12-14.jsonl")).exists();
        assertThat(lakeDir.resolve("2026-12-15.jsonl")).exists();
    }

    @Test
    void createsLakeDirectoryWhenItDoesNotExist() {
        Path missing = lakeDir.resolve("login");

        new DataLakeEventListener(missing.toFile(), new software.ulpgc.presencia.infrastructure.adapters.serializer.EventJsonSerializer()).on(event("event-1", "2026-12-14T10:00:00Z"));

        assertThat(missing.resolve("2026-12-14.jsonl")).exists();
    }

    private static LoginEvent event(String eventId, String occurredAt) {
        return new LoggedIn(eventId, Instant.parse(occurredAt), "person-1");
    }
}
