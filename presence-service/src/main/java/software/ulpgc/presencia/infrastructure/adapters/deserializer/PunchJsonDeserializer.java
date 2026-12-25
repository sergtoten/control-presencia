package software.ulpgc.presencia.infrastructure.adapters.deserializer;

import com.google.gson.Gson;
import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.Punch;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.infrastructure.adapters.dto.PunchJson;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

public class PunchJsonDeserializer implements Deserializer<List<Punch>> {

    private final Gson gson =  new Gson();

    @Override
    public List<Punch> deserialize(String input) {
        return Arrays.stream(gson.fromJson(input, PunchJson[].class))
                .map(PunchJsonDeserializer::toPunch)
                .toList();
    }

    private static Punch toPunch(PunchJson json) {
        return new Punch(ClockType.valueOf(json.type()), Instant.parse(json.occurredAt()));
    }
}
