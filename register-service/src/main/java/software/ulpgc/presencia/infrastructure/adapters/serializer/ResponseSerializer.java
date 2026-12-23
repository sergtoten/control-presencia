package software.ulpgc.presencia.infrastructure.adapters.serializer;

import com.google.gson.Gson;
import software.ulpgc.presencia.application.ports.Serializer;

public class ResponseSerializer implements Serializer<Object> {

    private final Gson gson = new Gson();

    @Override
    public String serialize(Object value) {
        return gson.toJson(value);
    }
}
