package software.ulpgc.presencia.infrastructure.adapters.directory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** GET requests to another service, shared by the HTTP directories. */
class ServiceClient {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private final String service;
    private final HttpClient client = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(TIMEOUT)
            .build();

    ServiceClient(String service) {
        this.service = service;
    }

    HttpResponse<String> get(String url) {
        return send(request(url).build());
    }

    HttpResponse<String> get(String url, String callerId) {
        return send(request(url).header("X-Person-Id", callerId).build());
    }

    IllegalStateException unexpected(HttpResponse<String> response) {
        return new IllegalStateException(service + " answered " + response.statusCode());
    }

    private HttpRequest.Builder request(String url) {
        return HttpRequest.newBuilder(URI.create(url)).timeout(TIMEOUT).GET();
    }

    private HttpResponse<String> send(HttpRequest request) {
        try {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new IllegalStateException(service + " is not reachable", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while asking " + service, e);
        }
    }
}
