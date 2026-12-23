package software.ulpgc.presencia.infrastructure.adapters.event;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presencia.application.model.ScheduleType;
import software.ulpgc.presencia.application.model.event.ScheduleDefined;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DataLakeEventListenerTest {

    @TempDir
    Path lake;

    private ScheduleDefined event(String id, String at) {
        return new ScheduleDefined(id, Instant.parse(at), "p1", "o1", "s1", ScheduleType.CONTINUOUS);
    }

    @Test
    void writesOneJsonLineInTheFileOfTheDay() throws IOException {
        new DataLakeEventListener(lake.toFile(), new software.ulpgc.presencia.infrastructure.adapters.serializer.EventJsonSerializer()).on(event("e1", "2027-01-05T10:00:00Z"));
        List<String> lines = Files.readAllLines(lake.resolve("2027-01-05.jsonl"));
        assertThat(lines).singleElement().satisfies(line -> assertThat(line)
                .contains("\"eventId\":\"e1\"").contains("\"source\":\"schedule-service\"")
                .contains("\"type\":\"ScheduleDefined\"").contains("\"scheduleType\":\"CONTINUOUS\""));
    }

    @Test
    void appendsEventsOfTheSameDay() throws IOException {
        DataLakeEventListener listener = new DataLakeEventListener(lake.toFile(), new software.ulpgc.presencia.infrastructure.adapters.serializer.EventJsonSerializer());
        listener.on(event("e1", "2027-01-05T08:00:00Z"));
        listener.on(event("e2", "2027-01-05T23:00:00Z"));
        assertThat(Files.readAllLines(lake.resolve("2027-01-05.jsonl"))).hasSize(2);
    }

    @Test
    void usesADifferentFileForEachDay() {
        DataLakeEventListener listener = new DataLakeEventListener(lake.toFile(), new software.ulpgc.presencia.infrastructure.adapters.serializer.EventJsonSerializer());
        listener.on(event("e1", "2027-01-05T10:00:00Z"));
        listener.on(event("e2", "2027-01-06T10:00:00Z"));
        assertThat(lake.resolve("2027-01-05.jsonl")).exists();
        assertThat(lake.resolve("2027-01-06.jsonl")).exists();
    }
}
