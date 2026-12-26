package software.ulpgc.presencia.infrastructure.adapters.lake;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.presencia.application.model.event.LakeEvent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FileEventLogTest {

    @TempDir
    Path lake;

    @Test
    void aBrokenLineDoesNotStopTheReading() throws IOException {
        Path folder = Files.createDirectory(lake.resolve("schedule"));
        Files.writeString(folder.resolve("2026-12-14.jsonl"), line("1") + "\n{broken\n" + line("2") + "\n");

        List<LakeEvent> events = new FileEventLog(lake.toFile()).readAll();

        assertThat(events).extracting(LakeEvent::eventId).containsExactly("1", "2");
    }

    private static String line(String id) {
        return "{\"eventId\":\"" + id + "\",\"occurredAt\":\"2026-12-14T09:00:00Z\",\"type\":\"ScheduleDefined\"}";
    }
}
