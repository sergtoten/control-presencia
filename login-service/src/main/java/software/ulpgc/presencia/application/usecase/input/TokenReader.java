package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;

public final class TokenReader {

    static final String TOKEN = "token";

    private TokenReader() {
    }

    public static Optional<String> from(UseCase.Input input) {
        return Optional.ofNullable(input.get(TOKEN))
                .filter(token -> !token.isBlank());
    }
}
