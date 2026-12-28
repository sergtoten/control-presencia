package software.ulpgc.presencia.infrastructure.adapters.directory;

import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;

import java.net.http.HttpResponse;
import java.util.Optional;

public class HttpMembershipDirectory implements MembershipDirectory {

    private final String baseUrl;
    private final ServiceClient client = new ServiceClient("organization-service");
    private final Deserializer<String> deserializer;

    public HttpMembershipDirectory(String baseUrl, Deserializer<String> deserializer) {
        this.baseUrl = baseUrl;
        this.deserializer = deserializer;
    }

    @Override
    public Optional<String> roleOf(String personId, String organizationId) {
        HttpResponse<String> response = client.get(baseUrl + "/internal/organizations/" + organizationId + "/members/" + personId + "/role");
        return switch (response.statusCode()) {
            case 200 -> Optional.of(deserializer.deserialize(response.body()));
            case 404 -> Optional.empty();
            default -> throw client.unexpected(response);
        };
    }
}
