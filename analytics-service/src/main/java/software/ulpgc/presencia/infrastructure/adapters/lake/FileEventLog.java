package software.ulpgc.presencia.infrastructure.adapters.lake;

import software.ulpgc.presencia.application.model.event.LakeEvent;
import software.ulpgc.presencia.application.ports.EventLog;
import software.ulpgc.presencia.infrastructure.adapters.lake.support.LakeLineParser;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Stream;

public class FileEventLog implements EventLog {


    private final File root;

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
                .map(LakeLineParser::parse)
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
}
