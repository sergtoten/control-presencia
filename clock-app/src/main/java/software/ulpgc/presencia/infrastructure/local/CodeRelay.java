package software.ulpgc.presencia.infrastructure.local;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** Hands the code read here to the web page open on this same computer. Only listens on loopback. */
public class CodeRelay implements AutoCloseable {

    public static final int PORT = 47613;
    private static final Set<String> WEB = Set.of("http://localhost:8080", "http://127.0.0.1:8080");

    private final HttpServer server;
    private final CountDownLatch delivered = new CountDownLatch(1);
    private volatile String code;

    public CodeRelay() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), PORT), 0);
        server.createContext("/code", this::answer);
        server.start();
    }

    /** The code must already be validated: six digits. */
    public void publish(String read) {
        code = read;
    }

    public void awaitDelivery(long seconds) throws InterruptedException {
        delivered.await(seconds, TimeUnit.SECONDS);
    }

    private void answer(HttpExchange exchange) throws IOException {
        try (exchange) {
            String origin = exchange.getRequestHeaders().getFirst("Origin");
            if (origin == null || !WEB.contains(origin)) {
                exchange.sendResponseHeaders(403, -1);
                return;
            }
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", origin);
            String read = code;
            if (read == null) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            byte[] body = ("{\"code\":\"" + read + "\"}").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            delivered.countDown();
        }
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
