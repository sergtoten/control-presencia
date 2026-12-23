package software.ulpgc.presencia.infrastructure.adapters;

import io.javalin.http.Context;
import software.ulpgc.presencia.application.usecase.support.SessionView;

public final class JavalinSessionHeaders {

    public static final String PERSON_ID = "X-Person-Id";

    private JavalinSessionHeaders() {
    }

    public static void add(Context context, Object body) {
        if (body instanceof SessionView session) context.header(PERSON_ID, session.personId());
    }
}
