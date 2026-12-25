package software.ulpgc.presencia.infrastructure.adapters.deserializer;

import com.google.gson.Gson;
import software.ulpgc.presencia.application.model.ExpectedSlot;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.infrastructure.adapters.dto.SlotJson;

import java.time.LocalTime;
import java.util.List;

public class SlotJsonDeserializer implements Deserializer<List<ExpectedSlot>> {

    private final Gson gson =  new Gson();

    private record Response(List<SlotJson> slots) {}

    @Override
    public List<ExpectedSlot> deserialize(String input) {
        return gson.fromJson(input, Response.class).slots().stream()
                .map(SlotJsonDeserializer::toExpectedSlot)
                .toList();
    }

    private static ExpectedSlot toExpectedSlot(SlotJson json) {
        return new ExpectedSlot(LocalTime.parse(json.start()),  LocalTime.parse(json.end()));
    }
}
