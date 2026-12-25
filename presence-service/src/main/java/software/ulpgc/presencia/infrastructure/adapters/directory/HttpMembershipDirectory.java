package software.ulpgc.presencia.infrastructure.adapters.directory;

import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.application.ports.directory.MembershipDirectory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

public class HttpMembershipDirectory implements MembershipDirectory {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private final String baseUrl;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final Deserializer<String> deserializer;

    public HttpMembershipDirectory(String baseUrl, Deserializer<String> deserializer) {
        this.baseUrl = baseUrl;
        this.deserializer = deserializer;
    }

    @Override
    public Optional<String> roleOf(String personId, String organizationId) {
        HttpResponse<String> response = get(baseUrl + "/internal/organizations/" + organizationId + "/members/" + personId + "/role");
        return switch (response.statusCode()) {
            case 200 -> Optional.of(deserializer.deserialize(response.body()));
            case 404 -> Optional.empty();
            default -> throw new IllegalStateException("organization-service answered " + response.statusCode());
        };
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
