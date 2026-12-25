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
                stub("login", "identifier", "password"),
                stub("logout", "token"),
                stub("verify", "token"),
                Assembly.javalinOutput())).start(0);
    }

    @AfterEach
    void stop() {
        app.stop();
    }

    @Test
    void logsIn() throws Exception {
        assertReaches("POST", "/login",
                "identifier=a&password=b",
                "login identifier:a password:b");
    }

    @Test
    void logsOut() throws Exception {
        assertReaches("POST", "/logout",
                "",
                "logout token:secret");
    }

    @Test
    void verifiesTheSession() throws Exception {
        assertReaches("GET", "/session",
                "",
                "verify token:secret");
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
