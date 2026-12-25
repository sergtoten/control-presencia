package software.ulpgc.presencia.infrastructure.adapters.deserializer;

import com.google.gson.Gson;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.infrastructure.adapters.dto.RoleJson;

public class RoleJsonDeserializer implements Deserializer<Role> {

    private final Gson gson = new Gson();

    @Override
    public Role deserialize(String input) {
        return Role.valueOf(gson.fromJson(input, RoleJson.class).role());
    }
}
