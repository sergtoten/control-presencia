package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Arrays;
import java.util.Optional;

final class EnumReader {

    private EnumReader() {
    }

    static <E extends Enum<E>> Optional<E> from(UseCase.Input input, String key, Class<E> type) {
        return Optional.ofNullable(input.get(key))
                .flatMap(raw -> Arrays.stream(type.getEnumConstants())
                        .filter(constant -> constant.name().equalsIgnoreCase(raw.trim()))
                        .findFirst());
    }
}
