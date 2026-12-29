package software.ulpgc.presencia.infrastructure.local;

import software.ulpgc.presencia.infrastructure.local.support.Responses;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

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

    @Override
    public void close() {
        server.stop(0);
    }

    public void publish(String read) {
        code = read;
    }

    public void awaitDelivery(long seconds) throws InterruptedException {
        delivered.await(seconds, TimeUnit.SECONDS);
    }

    private void answer(HttpExchange exchange) throws IOException {
        try (exchange) {
            String origin = exchange.getRequestHeaders().getFirst("Origin");
            if (isWeb(origin)) answerWeb(exchange, origin);
            else Responses.sendStatus(exchange, 403);
        }
    }

    private boolean isWeb(String origin) {
        return origin != null && WEB.contains(origin);
    }

    private void answerWeb(HttpExchange exchange, String origin) throws IOException {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", origin);
        String read = code;
        if (read == null) Responses.sendStatus(exchange, 204);
        else deliver(exchange, read);
    }

    private void deliver(HttpExchange exchange, String read) throws IOException {
        Responses.sendJson(exchange, "{\"code\":\"" + read + "\"}");
        delivered.countDown();
    }
}
