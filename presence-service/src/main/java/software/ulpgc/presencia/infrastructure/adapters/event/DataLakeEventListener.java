package software.ulpgc.presencia.infrastructure.adapters.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.ulpgc.presencia.application.model.event.IncidentRegistered;
import software.ulpgc.presencia.application.ports.Serializer;
import software.ulpgc.presencia.application.ports.event.EventListener;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.ZoneOffset;

public class DataLakeEventListener implements EventListener {

    private static final Logger LOG = LoggerFactory.getLogger(DataLakeEventListener.class);
    private final File root;
    private final Serializer<IncidentRegistered> serializer;

    public DataLakeEventListener(File root, Serializer<IncidentRegistered> serializer) {
        this.root = root;
        this.serializer = serializer;
    }

    @Override
    public synchronized void on(IncidentRegistered event) {
        String line = serializer.serialize(event);
        try {
            append(fileFor(event), line);
        } catch (IOException e) {
            LOG.error("Cannot write to datalake: {}", line, e);
        }
    }

    private void append(File file, String line) throws IOException {
        Files.createDirectories(root.toPath());
        Files.writeString(file.toPath(), line + "\n", StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    private File fileFor(IncidentRegistered event) {
        LocalDate day = LocalDate.ofInstant(event.occurredAt(), ZoneOffset.UTC);
        return new File(root, day + ".jsonl");
    }
}
