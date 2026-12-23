package software.ulpgc.presencia.infrastructure.adapters.serializer;

import com.google.gson.Gson;
import software.ulpgc.presencia.application.model.event.OrganizationEvent;
import software.ulpgc.presencia.application.ports.Serializer;
import software.ulpgc.presencia.infrastructure.adapters.dto.EventJsonMapper;

public class EventJsonSerializer implements Serializer<OrganizationEvent> {

    private final Gson gson = new Gson();

    @Override
    public String serialize(OrganizationEvent value) {
        return gson.toJson(EventJsonMapper.from(value));
    }
}
