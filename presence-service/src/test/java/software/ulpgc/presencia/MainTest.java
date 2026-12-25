package software.ulpgc.presencia;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.UseCase;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

class MainTest {

    private final HttpClient client = HttpClient.newHttpClient();
    private Javalin app;

    @BeforeEach
    void start() {
        app = Javalin.create(config -> Main.routes(config,
                stub("register", "organizationId", "personId", "type"),
                stub("list", "organizationId", "personId", "from", "to"),
                stub("daily", "organizationId", "personId", "date"),
                stub("period", "organizationId", "personId", "from", "to"),
                Assembly.javalinOutput())).start(0);
    }

    @AfterEach
    void stop() {
        app.stop();
    }

    @Test
    void registersAnIncident() throws Exception {
        assertReaches("POST", "/organizations/o1/people/p1/incidents",
                "type=t",
                "register organizationId:o1 personId:p1 type:t");
    }

    @Test
    void listsTheIncidents() throws Exception {
        assertReaches("GET", "/organizations/o1/people/p1/incidents?from=a&to=b",
                "",
                "list organizationId:o1 personId:p1 from:a to:b");
    }

    @Test
    void answersTheDailyReport() throws Exception {
        assertReaches("GET", "/organizations/o1/people/p1/report?date=d",
                "",
                "daily organizationId:o1 personId:p1 date:d");
    }

    @Test
    void answersThePeriodReport() throws Exception {
        assertReaches("GET", "/organizations/o1/people/p1/reports?from=a&to=b",
                "",
                "period organizationId:o1 personId:p1 from:a to:b");
    }


    private record Reply(int status, Object body) implements UseCase.Output {
    }

    private static UseCase stub(String name, String... keys) {
        return input -> {
            StringBuilder reached = new StringBuilder(name);
            for (String key : keys) reached.append(' ').append(key).append(':').append(input.get(key));
            return new Reply(200, reached.toString());
        };
    }

    private void assertReaches(String method, String path, String form, String expected)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + app.port() + path))
                .header("X-Person-Id", "caller")
                .header("Authorization", "Bearer secret")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .method(method, HttpRequest.BodyPublishers.ofString(form))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo("\"" + expected + "\"");
    }
}
