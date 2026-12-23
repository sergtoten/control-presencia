package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;

import java.util.HashMap;
import java.util.Map;

final class TestInput {

    private TestInput() {
    }

    static UseCase.Input of(String... keysAndValues) {
        Map<String, String> values = new HashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) values.put(keysAndValues[i], keysAndValues[i + 1]);
        return values::get;
    }

    static String body(UseCase.Output output) {
        return new com.google.gson.Gson().toJson(output.body());
    }
}
