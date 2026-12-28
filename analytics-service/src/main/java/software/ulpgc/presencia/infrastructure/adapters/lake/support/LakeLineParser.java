package software.ulpgc.presencia.infrastructure.adapters.lake.support;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.ulpgc.presencia.application.model.event.ClockPunched;
import software.ulpgc.presencia.application.model.event.ClockRefused;
import software.ulpgc.presencia.application.model.event.IncidentRecorded;
import software.ulpgc.presencia.application.model.event.LakeEvent;
import software.ulpgc.presencia.application.model.event.OtherActivity;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class LakeLineParser {

    private static final Logger LOG = LoggerFactory.getLogger(LakeLineParser.class);
    private static final Gson GSON = new Gson();

    private record LineJson(String eventId, String occurredAt, String type, String personId,
                            String organizationId, Map<String, String> data) {
    }

    private LakeLineParser() {
    }

    public static Optional<LakeEvent> parse(String line) {
        if (line.isBlank()) return Optional.empty();
        try {
            return Optional.of(toEvent(GSON.fromJson(line, LineJson.class)));
        } catch (JsonParseException | DateTimeParseException | NullPointerException e) {
            LOG.warn("Ignored line of the data lake: {}", line);
            return Optional.empty();
        }
    }

    private static LakeEvent toEvent(LineJson line) {
        return switch (line.type()) {
            case "ClockRecorded" -> punched(line);
            case "ClockRejected" -> refused(line);
            case "IncidentRegistered" -> incident(line);
            default -> other(line);
        };
    }

    private static ClockPunched punched(LineJson line) {
        return new ClockPunched(id(line), occurredAt(line), organization(line), person(line),
                "IN".equals(data(line).get("type")), "QR".equals(data(line).get("origin")));
    }

    private static ClockRefused refused(LineJson line) {
        return new ClockRefused(id(line), occurredAt(line), organization(line), person(line));
    }

    private static IncidentRecorded incident(LineJson line) {
        return new IncidentRecorded(id(line), occurredAt(line), organization(line),
                Objects.requireNonNull(data(line).get("affectedPersonId")),
                Objects.requireNonNull(data(line).get("type")),
                LocalDate.parse(data(line).get("date")));
    }

    private static OtherActivity other(LineJson line) {
        return new OtherActivity(id(line), occurredAt(line), organization(line), line.type());
    }

    private static String id(LineJson line) {
        return Objects.requireNonNull(line.eventId());
    }

    private static Instant occurredAt(LineJson line) {
        return Instant.parse(line.occurredAt());
    }

    private static Optional<String> organization(LineJson line) {
        return Optional.ofNullable(line.organizationId());
    }

    private static String person(LineJson line) {
        return Objects.requireNonNull(line.personId());
    }

    private static Map<String, String> data(LineJson line) {
        return Objects.requireNonNullElse(line.data(), Map.of());
    }
}