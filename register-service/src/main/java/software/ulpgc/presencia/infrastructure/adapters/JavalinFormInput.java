package software.ulpgc.presencia.infrastructure.adapters;

import io.javalin.http.Context;
import software.ulpgc.presencia.application.UseCase;


public class JavalinFormInput implements UseCase.Input {

    private final Context context;
    public JavalinFormInput(Context context) {
        this.context = context;
    }
    @Override
    public String get(String key) {
        return context.formParam(key);
    }
}
