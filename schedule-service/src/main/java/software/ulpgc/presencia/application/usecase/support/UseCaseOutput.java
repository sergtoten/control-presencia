package software.ulpgc.presencia.application.usecase.support;

import com.google.gson.Gson;
import software.ulpgc.presencia.application.UseCase;

import java.nio.charset.StandardCharsets;
import java.util.List;

public record UseCaseOutput(int status, byte[] result) implements UseCase.Output {
    private static final Gson GSON = new Gson();

    public static UseCaseOutput json(int status, String body) {
        return new UseCaseOutput(status, body.getBytes(StandardCharsets.UTF_8));
    }

    public static UseCaseOutput error(int status, String message) {
        return json(status, GSON.toJson(new ErrorBody(message)));
    }

    public static UseCaseOutput body(int status, Object body) {
        return json(status, GSON.toJson(body));
    }

    public static UseCaseOutput list(int status, List<?> items) {
        return json(status, GSON.toJson(items));
    }

    public static UseCaseOutput unauthorized() {
        return error(401, "missing or malformed caller");
    }

    public static UseCaseOutput badRequest(String field) {
        return error(400, "missing or malformed " + field);
    }

    private record ErrorBody(String error) {}
}
