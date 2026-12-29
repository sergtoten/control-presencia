package software.ulpgc.presencia.infrastructure.http.support;

import com.google.gson.Gson;
import software.ulpgc.presencia.application.ServiceException;
import software.ulpgc.presencia.application.model.Session;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.stream.Collectors;

public class HttpTransport {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final int NO_RESPONSE = 0;

    private record ErrorJson(String error) {
    }

    private final String baseUrl;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final Gson gson = new Gson();

    public HttpTransport(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String get(String path, Session session) {
        return bodyOf(send(request(path, session).GET()));
    }

    public String post(String path, Session session, Map<String, String> form) {
        return bodyOf(send(request(path, session)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(encode(form)))));
    }

    private HttpRequest.Builder request(String path, Session session) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(baseUrl + path)).timeout(TIMEOUT);
        return session == null ? builder : builder.header("Authorization", "Bearer " + session.token());
    }

    private String encode(Map<String, String> form) {
        return form.entrySet().stream()
                .map(field -> field.getKey() + "=" + URLEncoder.encode(field.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
    }

    private HttpResponse<String> send(HttpRequest.Builder request) {
        try {
            return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new ServiceException(NO_RESPONSE, "unreachable");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServiceException(NO_RESPONSE, "interrupted");
        }
    }

    private String bodyOf(HttpResponse<String> response) {
        if (response.statusCode() >= 300) throw rejection(response);
        return response.body();
    }

    private ServiceException rejection(HttpResponse<String> response) {
        String message = response.body().startsWith("{")
                ? gson.fromJson(response.body(), ErrorJson.class).error()
                : "unexpected error";
        return new ServiceException(response.statusCode(), message);
    }
}
