package software.ulpgc.presencia.infrastructure.adapters.deserializer;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import software.ulpgc.presencia.application.ports.Deserializer;

import java.util.Arrays;
import java.util.List;

public class DaysJsonDeserializer implements Deserializer<List<String>> {

    private final Gson gson = new Gson();

    @Override
    public List<String> deserialize(String input) {
        try {
            String[] values = gson.fromJson(input, String[].class);
            return values == null ? null : Arrays.stream(values).toList();
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("malformed json", e);
        }
    }
}
