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
                stub("define", "organizationId", "name"),
                stub("list", "organizationId", "callerId"),
                stub("assign", "organizationId", "scheduleId", "assignments"),
                stub("addException", "organizationId", "date"),
                stub("deleteAssignment", "organizationId", "assignmentId"),
                stub("deleteException", "organizationId", "exceptionId"),
                stub("listAssignments", "organizationId", "personId"),
                stub("expectedSlots", "organizationId", "personId", "date"),
                Assembly.javalinOutput())).start(0);
    }

    @AfterEach
    void stop() {
        app.stop();
    }

    @Test
    void definesASchedule() throws Exception {
        assertReaches("POST", "/organizations/o1/schedules",
                "name=n",
                "define organizationId:o1 name:n");
    }

    @Test
    void listsTheSchedules() throws Exception {
        assertReaches("GET", "/organizations/o1/schedules",
                "",
                "list organizationId:o1 callerId:caller");
    }

    @Test
    void assignsASchedule() throws Exception {
        assertReaches("POST", "/organizations/o1/schedules/s1/assignments",
                "assignments=a",
                "assign organizationId:o1 scheduleId:s1 assignments:a");
    }

    @Test
    void addsAnException() throws Exception {
        assertReaches("POST", "/organizations/o1/exceptions",
                "date=d",
                "addException organizationId:o1 date:d");
    }

    @Test
    void deletesAnAssignment() throws Exception {
        assertReaches("DELETE", "/organizations/o1/assignments/a1",
                "",
                "deleteAssignment organizationId:o1 assignmentId:a1");
    }

    @Test
    void deletesAnException() throws Exception {
        assertReaches("DELETE", "/organizations/o1/exceptions/e1",
                "",
                "deleteException organizationId:o1 exceptionId:e1");
    }

    @Test
    void listsTheAssignments() throws Exception {
        assertReaches("GET", "/organizations/o1/people/p1/assignments",
                "",
                "listAssignments organizationId:o1 personId:p1");
    }

    @Test
    void answersTheExpectedSlots() throws Exception {
        assertReaches("GET", "/organizations/o1/people/p1/expected-slots?date=d",
                "",
                "expectedSlots organizationId:o1 personId:p1 date:d");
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
