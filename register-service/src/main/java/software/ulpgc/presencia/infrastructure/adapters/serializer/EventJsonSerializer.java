package software.ulpgc.presencia.infrastructure.adapters.serializer;

import com.google.gson.Gson;
import software.ulpgc.presencia.application.model.event.RegisterEvent;
import software.ulpgc.presencia.application.ports.Serializer;
import software.ulpgc.presencia.infrastructure.adapters.dto.EventJsonMapper;

public class EventJsonSerializer implements Serializer<RegisterEvent> {

    private final Gson gson = new Gson();

    @Override
    public String serialize(RegisterEvent value) {
        return gson.toJson(EventJsonMapper.from(value));
    }
}
