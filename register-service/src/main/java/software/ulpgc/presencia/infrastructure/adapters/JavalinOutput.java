package software.ulpgc.presencia.infrastructure.adapters;

import io.javalin.http.Context;
import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.ports.Serializer;

public class JavalinOutput {

    private final Serializer<Object> serializer;

    public JavalinOutput(Serializer<Object> serializer) {
        this.serializer = serializer;
    }

    public void write(Context context, UseCase.Output output) {
        context.status(output.status())
                .contentType("application/json")
                .result(serializer.serialize(output.body()));
    }
}
