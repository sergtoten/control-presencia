package software.ulpgc.presencia;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.application.usecase.CurrentStatusUseCase;
import software.ulpgc.presencia.application.usecase.Doubles.Events;
import software.ulpgc.presencia.application.usecase.Doubles.InMemoryCodes;
import software.ulpgc.presencia.application.usecase.Doubles.InMemoryPunches;
import software.ulpgc.presencia.application.usecase.Doubles.MovableClock;
import software.ulpgc.presencia.application.usecase.GenerateClockCodeUseCase;
import software.ulpgc.presencia.application.usecase.ListPunchesUseCase;
import software.ulpgc.presencia.application.usecase.RecordClockUseCase;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presencia.application.usecase.Doubles.*;

class MainTest {

    private final HttpClient client = HttpClient.newHttpClient();
    private Javalin app;

    @BeforeEach
    void start() {
        MovableClock clock = new MovableClock();
        InMemoryCodes codes = new InMemoryCodes();
        InMemoryPunches punches = new InMemoryPunches();
        Events events = new Events();
        app = Javalin.create(config -> Main.routes(config,
                new GenerateClockCodeUseCase(clock, directory(), codes, () -> "123456", events),
                new RecordClockUseCase(clock, directory(), codes, punches, events),
                new CurrentStatusUseCase(directory(), punches),
                new ListPunchesUseCase(java.time.ZoneId.of("Atlantic/Canary"), directory(), punches),
                Assembly.javalinOutput())).start(0);
    }

    @AfterEach
    void stop() {
        app.stop();
    }

    private HttpRequest.Builder request(String path, String caller) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + app.port() + "/organizations/" + ORG + path))
                .header("X-Person-Id", caller);
    }

    private HttpResponse<String> send(HttpRequest.Builder request) throws IOException, InterruptedException {
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void theFourRoutesWorkTogether() throws Exception {
        HttpResponse<String> code = send(request("/codes", ADMIN).POST(HttpRequest.BodyPublishers.noBody()));
        assertThat(code.statusCode()).isEqualTo(201);
        assertThat(code.headers().firstValue("Content-Type")).hasValueSatisfying(type -> assertThat(type).startsWith("application/json"));
        assertThat(code.body()).contains("\"code\":\"123456\"");

        HttpResponse<String> punch = send(request("/punches", EMPLOYEE)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("code=123456&type=IN&origin=CODE")));
        assertThat(punch.statusCode()).isEqualTo(201);

        assertThat(send(request("/people/" + EMPLOYEE + "/status", EMPLOYEE)).body()).contains("\"present\":true");

        HttpResponse<String> history = send(request("/people/" + EMPLOYEE + "/punches?from=2027-01-05&to=2027-01-05", EMPLOYEE));
        assertThat(history.statusCode()).isEqualTo(200);
        assertThat(history.body()).contains("\"type\":\"IN\"");
    }

    @Test
    void errorsReachTheClientAsJson() throws Exception {
        HttpResponse<String> response = send(request("/codes", EMPLOYEE).POST(HttpRequest.BodyPublishers.noBody()));
        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.body()).isEqualTo("{\"error\":\"Not allowed to generate a code\"}");
    }
}
