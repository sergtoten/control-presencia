package software.ulpgc.presencia.application.usecase.support;

import software.ulpgc.presencia.application.UseCase;

import java.util.Arrays;
import java.util.Optional;

public final class RequiredInput {

    public record Field(String name, Optional<?> value) {
    }

    private RequiredInput() {
    }

    public static Field field(String name, Optional<?> value) {
        return new Field(name, value);
    }

    public static Optional<UseCase.Output> check(Optional<String> callerId, Field... fields) {
        if (callerId.isEmpty()) return Optional.of(UseCaseOutput.unauthorized());
        return checkFields(fields);
    }

    public static Optional<UseCase.Output> checkFields(Field... fields) {
        return Arrays.stream(fields)
                .filter(field -> field.value().isEmpty())
                .findFirst()
                .map(field -> UseCaseOutput.badRequest(field.name()));
    }
}
