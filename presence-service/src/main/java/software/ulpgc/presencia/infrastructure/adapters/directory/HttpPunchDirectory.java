package software.ulpgc.presencia.infrastructure.adapters.directory;

import software.ulpgc.presencia.application.model.Punch;
import software.ulpgc.presencia.application.ports.Deserializer;
import software.ulpgc.presencia.application.ports.directory.PunchDirectory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

public class HttpPunchDirectory implements PunchDirectory {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private final String baseUrl;
    private final Deserializer<List<Punch>> deserializer;
    private final HttpClient client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
    public HttpPunchDirectory(String baseUrl, Deserializer<List<Punch>> deserializer) {
        this.baseUrl = baseUrl;
        this.deserializer = deserializer;
    }

    @Override
    public List<Punch> punchOf(String callerId, String organizationId, String personId, LocalDate from, LocalDate to) {
        HttpResponse<String> response = get(baseUrl + "/organizations/" + organizationId + "/people/" + personId + "/punches?from=" + from + "&to=" + to, callerId);
        if (response.statusCode() != 200)
            throw new IllegalStateException("clock-service answered " + response.statusCode());
        return deserializer.deserialize(response.body());
    }

    private HttpResponse<String> get(String url, String callerId) {
        try {
            return httpResponse(url, callerId);
        } catch (IOException e) {
            throw new IllegalStateException("clock-service is not reachable", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while asking clock-service", e);
        }
    }

    private HttpResponse<String> httpResponse(String url, String callerId) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("X-Person-Id", callerId)
                .timeout(TIMEOUT).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
