package software.ulpgc.presencia.infrastructure.adapters.event;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presencia.application.model.event.UserRegistered;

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
        listener.on(event("event-1", "2026-12-14T10:00:00Z", "person-1"));

        List<String> lines = Files.readAllLines(lakeDir.resolve("2026-12-14.jsonl"));
        assertThat(lines).hasSize(1);
        JsonObject json = JsonParser.parseString(lines.getFirst()).getAsJsonObject();
        assertThat(json.get("eventId").getAsString()).isEqualTo("event-1");
        assertThat(json.get("occurredAt").getAsString()).isEqualTo("2026-12-14T10:00:00Z");
        assertThat(json.get("source").getAsString()).isEqualTo("register-service");
        assertThat(json.get("type").getAsString()).isEqualTo("UserRegistered");
        assertThat(json.get("personId").getAsString()).isEqualTo("person-1");
    }

    @Test
    void appendsEventsOfTheSameDayToTheSameFile() throws IOException {
        listener.on(event("event-1", "2026-12-14T10:00:00Z", "person-1"));
        listener.on(event("event-2", "2026-12-14T11:30:00Z", "person-2"));

        List<String> lines = Files.readAllLines(lakeDir.resolve("2026-12-14.jsonl"));
        assertThat(lines).hasSize(2);
        assertThat(lines.get(0)).contains("event-1");
        assertThat(lines.get(1)).contains("event-2");
    }

    @Test
    void writesEventsOfDifferentDaysToDifferentFiles() {
        listener.on(event("event-1", "2026-12-14T23:59:59Z", "person-1"));
        listener.on(event("event-2", "2026-12-15T00:00:01Z", "person-2"));

        assertThat(lakeDir.resolve("2026-12-14.jsonl")).exists();
        assertThat(lakeDir.resolve("2026-12-15.jsonl")).exists();
    }

    @Test
    void createsLakeDirectoryWhenItDoesNotExist() {
        Path missing = lakeDir.resolve("register");
        DataLakeEventListener other = new DataLakeEventListener(missing.toFile(), new software.ulpgc.presencia.infrastructure.adapters.serializer.EventJsonSerializer());

        other.on(event("event-1", "2026-12-14T10:00:00Z", "person-1"));

        assertThat(missing.resolve("2026-12-14.jsonl")).exists();
    }

    private static UserRegistered event(String eventId, String occurredAt, String personId) {
        return new UserRegistered(eventId, Instant.parse(occurredAt), personId);
    }
}
