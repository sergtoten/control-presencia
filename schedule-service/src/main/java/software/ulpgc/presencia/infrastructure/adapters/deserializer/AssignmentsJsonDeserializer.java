package software.ulpgc.presencia.infrastructure.adapters.deserializer;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.application.usecase.input.AssignmentEntry;
import software.ulpgc.presencia.infrastructure.adapters.dto.AssignmentJson;

import java.util.Arrays;
import java.util.List;

public class AssignmentsJsonDeserializer implements Deserializer<List<AssignmentEntry>> {

    private final Gson gson = new Gson();

    @Override
    public List<AssignmentEntry> deserialize(String input) {
        try {
            AssignmentJson[] values = gson.fromJson(input, AssignmentJson[].class);
            return values == null ? null : Arrays.stream(values).map(AssignmentsJsonDeserializer::toEntry).toList();
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("malformed json", e);
        }
    }

    private static AssignmentEntry toEntry(AssignmentJson json) {
        return json == null ? null
                : new AssignmentEntry(json.personId(), json.from(), json.to(), json.date(), json.shift());
    }
}
