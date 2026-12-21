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
            case "organizationId", "scheduleId", "personId", "assignmentId", "exceptionId" -> context.pathParamMap().get(key);
            default -> formOrQuery(key);
        };
    }

    private String formOrQuery(String key) {
        String form = context.formParam(key);
        return form != null ? form : context.queryParam(key);
    }
}
