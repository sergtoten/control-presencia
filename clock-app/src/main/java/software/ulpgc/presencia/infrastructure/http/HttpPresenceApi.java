package software.ulpgc.presencia.infrastructure.http;

import com.google.gson.Gson;
import software.ulpgc.presencia.application.ServiceException;
import software.ulpgc.presencia.application.model.ClockOrigin;
import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.IssuedCode;
import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.model.Status;
import software.ulpgc.presencia.application.ports.AccountGateway;
import software.ulpgc.presencia.application.ports.ClockGateway;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class HttpPresenceApi implements AccountGateway, ClockGateway {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private record StatusJson(boolean present, String since) {
    }

    private record CodeJson(String code, String expiresAt) {
    }

    private record ErrorJson(String error) {
    }

    private final String baseUrl;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final Gson gson = new Gson();

    public HttpPresenceApi(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    @Override
    public Session login(String identifier, String password) {
        String body = post("/login", null, Map.of("identifier", identifier, "password", password));
        return gson.fromJson(body, Session.class);
    }

    @Override
    public void logout(Session session) {
        post("/logout", session, Map.of());
    }

    @Override
    public List<Organization> organizationsOf(Session session) {
        return List.of(gson.fromJson(get("/organizations", session), Organization[].class));
    }

    @Override
    public Status statusOf(Session session, String organizationId) {
        String path = "/organizations/" + organizationId + "/people/" + session.personId() + "/status";
        StatusJson json = gson.fromJson(get(path, session), StatusJson.class);
        return new Status(json.present() ? Optional.of(Instant.parse(json.since())) : Optional.empty());
    }

    @Override
    public void punch(Session session, String organizationId, ClockType type, ClockOrigin origin, String code) {
        post("/organizations/" + organizationId + "/punches", session,
                Map.of("type", type.name(), "origin", origin.name(), "code", code));
    }

    @Override
    public IssuedCode issueCode(Session session, String organizationId) {
        String body = post("/organizations/" + organizationId + "/codes", session, Map.of());
        CodeJson json = gson.fromJson(body, CodeJson.class);
        return new IssuedCode(json.code(), Instant.parse(json.expiresAt()));
    }

    private String get(String path, Session session) {
        return send(request(path, session).GET());
    }

    private String post(String path, Session session, Map<String, String> form) {
        String body = form.entrySet().stream()
                .map(field -> field.getKey() + "=" + URLEncoder.encode(field.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        return send(request(path, session)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body)));
    }

    private HttpRequest.Builder request(String path, Session session) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(baseUrl + path)).timeout(TIMEOUT);
        return session == null ? builder : builder.header("Authorization", "Bearer " + session.token());
    }

    private String send(HttpRequest.Builder request) {
        try {
            HttpResponse<String> response = client.send(request.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) throw rejection(response);
            return response.body();
        } catch (IOException e) {
            throw new ServiceException(0, "unreachable");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServiceException(0, "interrupted");
        }
    }

    private ServiceException rejection(HttpResponse<String> response) {
        String message = response.body().startsWith("{")
                ? gson.fromJson(response.body(), ErrorJson.class).error()
                : "unexpected error";
        return new ServiceException(response.statusCode(), message);
    }
}
