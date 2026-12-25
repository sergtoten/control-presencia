package software.ulpgc.presencia.infrastructure.adapters.deserializer;

import com.google.gson.Gson;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.infrastructure.adapters.dto.RoleJson;

public class RoleJsonDeserializer implements Deserializer<String> {

    private final Gson gson = new Gson();

    @Override
    public String deserialize(String input) {
        return gson.fromJson(input, RoleJson.class).role();
    }
}
