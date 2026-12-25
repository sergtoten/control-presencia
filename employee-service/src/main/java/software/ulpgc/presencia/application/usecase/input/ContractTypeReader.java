package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;

public final class ContractTypeReader {

    static final String CONTRACT_TYPE = "contractType";
    static final int MAX_LENGTH = 30;

    public static Optional<String> from(UseCase.Input input) {
        return TextReader.from(input, CONTRACT_TYPE, MAX_LENGTH);
    }
}
