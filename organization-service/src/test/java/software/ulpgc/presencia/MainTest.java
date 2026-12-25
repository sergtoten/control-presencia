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
                stub("create", "callerId", "name"),
                stub("listMine", "callerId"),
                stub("listMembers", "organizationId"),
                stub("add", "organizationId", "dni", "role"),
                stub("changeRole", "organizationId", "memberId", "role"),
                stub("remove", "organizationId", "memberId"),
                stub("getRole", "organizationId", "memberId"),
                stub("listRoles", "organizationId"),
                Assembly.javalinOutput())).start(0);
    }

    @AfterEach
    void stop() {
        app.stop();
    }

    @Test
    void createsAnOrganization() throws Exception {
        assertReaches("POST", "/organizations",
                "name=n",
                "create callerId:caller name:n");
    }

    @Test
    void listsMyOrganizations() throws Exception {
        assertReaches("GET", "/organizations",
                "",
                "listMine callerId:caller");
    }

    @Test
    void listsTheMembers() throws Exception {
        assertReaches("GET", "/organizations/o1/members",
                "",
                "listMembers organizationId:o1");
    }

    @Test
    void addsAMember() throws Exception {
        assertReaches("POST", "/organizations/o1/members",
                "dni=d&role=r",
                "add organizationId:o1 dni:d role:r");
    }

    @Test
    void changesTheRole() throws Exception {
        assertReaches("PUT", "/organizations/o1/members/m1/role",
                "role=r",
                "changeRole organizationId:o1 memberId:m1 role:r");
    }

    @Test
    void removesAMember() throws Exception {
        assertReaches("DELETE", "/organizations/o1/members/m1",
                "",
                "remove organizationId:o1 memberId:m1");
    }

    @Test
    void answersTheInternalRole() throws Exception {
        assertReaches("GET", "/internal/organizations/o1/members/m1/role",
                "",
                "getRole organizationId:o1 memberId:m1");
    }

    @Test
    void answersTheInternalMembers() throws Exception {
        assertReaches("GET", "/internal/organizations/o1/members",
                "",
                "listRoles organizationId:o1");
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
