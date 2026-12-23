package software.ulpgc.presencia.infrastructure.adapters.deserializer;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.application.usecase.input.SlotEntry;
import software.ulpgc.presencia.infrastructure.adapters.dto.SlotJson;

import java.util.Arrays;
import java.util.List;

public class SlotsJsonDeserializer implements Deserializer<List<SlotEntry>> {

    private final Gson gson = new Gson();

    @Override
    public List<SlotEntry> deserialize(String input) {
        try {
            SlotJson[] values = gson.fromJson(input, SlotJson[].class);
            return values == null ? null : Arrays.stream(values).map(SlotsJsonDeserializer::toEntry).toList();
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("malformed json", e);
        }
    }

    private static SlotEntry toEntry(SlotJson json) {
        return json == null ? null : new SlotEntry(json.start(), json.end(), json.name());
    }
}
