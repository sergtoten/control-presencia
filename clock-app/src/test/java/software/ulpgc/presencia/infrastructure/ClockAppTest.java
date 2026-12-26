package software.ulpgc.presencia.infrastructure;

import org.junit.jupiter.api.Test;
import software.ulpgc.presencia.infrastructure.local.CodeRelay;
import software.ulpgc.presencia.infrastructure.qr.ZxingQrImages;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

class ClockAppTest {

    @Test
    void theGeneratedQrIsReadBackAsTheSameCode() {
        ZxingQrImages qr = new ZxingQrImages();

        assertThat(qr.read(qr.generate("048213", 300))).contains("048213");
    }

    @Test
    void theRelayOnlyAnswersTheWebPage() throws Exception {
        try (CodeRelay relay = new CodeRelay()) {
            relay.publish("048213");

            assertThat(ask("http://evil.example").statusCode()).isEqualTo(403);
            assertThat(ask("http://localhost:8080").body()).isEqualTo("{\"code\":\"048213\"}");
        }
    }

    private static HttpResponse<String> ask(String origin) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + CodeRelay.PORT + "/code"))
                .header("Origin", origin)
                .build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }
}
