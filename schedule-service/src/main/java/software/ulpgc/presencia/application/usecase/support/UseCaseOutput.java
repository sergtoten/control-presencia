package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.UseCase;

public record UseCaseOutput(int status, Object body) implements UseCase.Output {

    public static UseCaseOutput body(int status, Object body) {
        return new UseCaseOutput(status, body);
    }

    public static UseCaseOutput error(int status, String message) {
        return new UseCaseOutput(status, new ErrorBody(message));
    }

    public static UseCaseOutput unauthorized() {
        return error(401, "missing or malformed caller");
    }

    public static UseCaseOutput badRequest(String field) {
        return error(400, "missing or malformed " + field);
    }

    public record ErrorBody(String error) {}
}
