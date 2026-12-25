package software.ulpgc.presencia.infrastructure.adapters.deserializer;

import com.google.gson.Gson;
import software.ulpgc.presencia.application.model.Member;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.infrastructure.adapters.dto.MemberJson;

import java.util.Arrays;
import java.util.List;

public class MembersJsonDeserializer implements Deserializer<List<Member>> {

    private final Gson gson = new Gson();

    @Override
    public List<Member> deserialize(String input) {
        return Arrays.stream(gson.fromJson(input, MemberJson[].class))
                .map(MembersJsonDeserializer::toMember)
                .toList();
    }

    private static Member toMember(MemberJson json) {
        return new Member(json.memberId(), Role.valueOf(json.role()));
    }
}
