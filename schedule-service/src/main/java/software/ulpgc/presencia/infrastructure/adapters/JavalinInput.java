package software.ulpgc.presencia.infrastructure.adapters;

import com.google.gson.Gson;
import io.javalin.http.Context;
import software.ulpgc.presencia.application.UseCase;


public class JavalinInput implements UseCase.Input {

    public static final String PERSON_ID = "X-Person-Id";
    private final Context context;
    private final Gson gson = new Gson();

    public JavalinInput(Context context) {
        this.context = context;
    }

    @Override
    public String get(String key) {
        return switch (key) {
            case "callerId" -> context.header(PERSON_ID);
            case "organizationId", "memberId" -> context.pathParamMap().get(key);
            default -> context.formParam(key);
        };
    }
}
