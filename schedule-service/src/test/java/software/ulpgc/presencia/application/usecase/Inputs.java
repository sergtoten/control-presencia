package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;

import java.util.HashMap;
import java.util.Map;

public final class Inputs {

    private Inputs() {
    }

    public static UseCase.Input of(String... keysAndValues) {
        Map<String, String> values = new HashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) values.put(keysAndValues[i], keysAndValues[i + 1]);
        return values::get;
    }

    public static UseCase.Input with(String[] base, String... overrides) {
        String[] all = new String[base.length + overrides.length];
        System.arraycopy(base, 0, all, 0, base.length);
        System.arraycopy(overrides, 0, all, base.length, overrides.length);
        return of(all);
    }
}
