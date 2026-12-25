package software.ulpgc.presencia.infrastructure.adapters.lake;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import software.ulpgc.presencia.application.model.event.ClockPunched;
import software.ulpgc.presencia.application.model.event.ClockRefused;
import software.ulpgc.presencia.application.model.event.IncidentRecorded;
import software.ulpgc.presencia.application.model.event.LakeEvent;
import software.ulpgc.presencia.application.model.event.OtherActivity;
import software.ulpgc.presencia.application.ports.EventLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

/** Reads the JSONL files every service writes under its own folder of the lake. */
public class FileEventLog implements EventLog {

    private static final Logger LOG = LoggerFactory.getLogger(FileEventLog.class);

    private record LineJson(String eventId, String occurredAt, String type, String personId,
                            String organizationId, Map<String, String> data) {
    }

    private final File root;
    private final Gson gson = new Gson();

    public FileEventLog(File root) {
        this.root = root;
    }

    @Override
    public List<LakeEvent> readAll() {
        return Arrays.stream(listOf(root))
                .filter(File::isDirectory)
                .flatMap(folder -> Arrays.stream(listOf(folder)))
                .filter(file -> file.getName().endsWith(".jsonl"))
                .sorted(Comparator.comparing(File::getName))
                .flatMap(this::linesOf)
                .map(this::parse)
                .flatMap(Optional::stream)
                .toList();
    }

    private static File[] listOf(File folder) {
        return Objects.requireNonNullElse(folder.listFiles(), new File[0]);
    }

    private Stream<String> linesOf(File file) {
        try {
            return Files.readAllLines(file.toPath(), StandardCharsets.UTF_8).stream();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the data lake", e);
        }
    }

    // A broken line must not stop the rest of the lake from being read.
    private Optional<LakeEvent> parse(String line) {
        if (line.isBlank()) return Optional.empty();
        try {
            return Optional.of(toEvent(gson.fromJson(line, LineJson.class)));
        } catch (JsonParseException | DateTimeParseException | NullPointerException e) {
            LOG.warn("Ignored line of the data lake: {}", line);
            return Optional.empty();
        }
    }

    private LakeEvent toEvent(LineJson line) {
        String id = Objects.requireNonNull(line.eventId());
        Instant at = Instant.parse(line.occurredAt());
        Optional<String> organization = Optional.ofNullable(line.organizationId());
        Map<String, String> data = Objects.requireNonNullElse(line.data(), Map.of());
        return switch (line.type()) {
            case "ClockRecorded" -> new ClockPunched(id, at, organization, Objects.requireNonNull(line.personId()),
                    "IN".equals(data.get("type")), "QR".equals(data.get("origin")));
            case "ClockRejected" -> new ClockRefused(id, at, organization, Objects.requireNonNull(line.personId()));
            case "IncidentRegistered" -> new IncidentRecorded(id, at, organization,
                    Objects.requireNonNull(data.get("affectedPersonId")),
                    Objects.requireNonNull(data.get("type")), LocalDate.parse(data.get("date")));
            default -> new OtherActivity(id, at, organization, line.type());
        };
    }
}
