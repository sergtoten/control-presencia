package software.ulpgc.presencia.infrastructure.http;

import com.google.gson.Gson;
import software.ulpgc.presencia.application.model.ClockOrigin;
import software.ulpgc.presencia.application.model.ClockType;
import software.ulpgc.presencia.application.model.IssuedCode;
import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.model.Status;
import software.ulpgc.presencia.application.ports.AccountGateway;
import software.ulpgc.presencia.application.ports.ClockGateway;
import software.ulpgc.presencia.infrastructure.http.support.HttpTransport;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class HttpPresenceApi implements AccountGateway, ClockGateway {

    private record StatusJson(boolean present, String since) {
    }

    private record CodeJson(String code, String expiresAt) {
    }

    private final HttpTransport http;
    private final Gson gson = new Gson();

    public HttpPresenceApi(String baseUrl) {
        this.http = new HttpTransport(baseUrl);
    }

    @Override
    public Session login(String identifier, String password) {
        String body = http.post("/login", null, Map.of("identifier", identifier, "password", password));
        return gson.fromJson(body, Session.class);
    }

    @Override
    public void logout(Session session) {
        http.post("/logout", session, Map.of());
    }

    @Override
    public List<Organization> organizationsOf(Session session) {
        return List.of(gson.fromJson(http.get("/organizations", session), Organization[].class));
    }

    @Override
    public Status statusOf(Session session, String organizationId) {
        String path = "/organizations/" + organizationId + "/people/" + session.personId() + "/status";
        StatusJson json = gson.fromJson(http.get(path, session), StatusJson.class);
        return new Status(json.present() ? Optional.of(Instant.parse(json.since())) : Optional.empty());
    }

    @Override
    public void punch(Session session, String organizationId, ClockType type, ClockOrigin origin, String code) {
        http.post("/organizations/" + organizationId + "/punches", session,
                Map.of("type", type.name(), "origin", origin.name(), "code", code));
    }

    @Override
    public IssuedCode issueCode(Session session, String organizationId) {
        String body = http.post("/organizations/" + organizationId + "/codes", session, Map.of());
        CodeJson json = gson.fromJson(body, CodeJson.class);
        return new IssuedCode(json.code(), Instant.parse(json.expiresAt()));
    }
}
