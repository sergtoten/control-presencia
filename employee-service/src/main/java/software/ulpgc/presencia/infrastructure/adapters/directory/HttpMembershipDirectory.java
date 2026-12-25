package software.ulpgc.presencia.infrastructure.adapters.directory;

import software.ulpgc.presencia.application.model.Member;
import software.ulpgc.presencia.application.model.Role;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

public class HttpMembershipDirectory implements MembershipDirectory {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private final String baseUrl;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final Deserializer<Role> roleDeserializer;
    private final Deserializer<List<Member>> membersDeserializer;

    public HttpMembershipDirectory(String baseUrl, Deserializer<Role> roleDeserializer,
                                   Deserializer<List<Member>> membersDeserializer) {
        this.baseUrl = baseUrl;
        this.roleDeserializer = roleDeserializer;
        this.membersDeserializer = membersDeserializer;
    }

    @Override
    public Optional<Role> roleOf(String personId, String organizationId) {
        HttpResponse<String> response = get(membersUrl(organizationId) + "/" + personId + "/role");
        return switch (response.statusCode()) {
            case 200 -> Optional.of(roleDeserializer.deserialize(response.body()));
            case 404 -> Optional.empty();
            default -> throw unexpected(response);
        };
    }

    @Override
    public List<Member> membersOf(String organizationId) {
        HttpResponse<String> response = get(membersUrl(organizationId));
        if (response.statusCode() != 200) throw unexpected(response);
        return membersDeserializer.deserialize(response.body());
    }

    private String membersUrl(String organizationId) {
        return baseUrl + "/internal/organizations/" + organizationId + "/members";
    }

    private static IllegalStateException unexpected(HttpResponse<String> response) {
        return new IllegalStateException("organization-service answered " + response.statusCode());
    }

    private HttpResponse<String> get(String url) {
        try {
            return response(url);
        } catch (IOException e) {
            throw new IllegalStateException("organization-service is not reachable", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while asking organization-service", e);
        }
    }

    private HttpResponse<String> response(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(TIMEOUT).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
