package software.ulpgc.presencia;

import io.javalin.Javalin;

public class Main {

    static void main() {
        Settings settings = Settings.fromEnvironment();
        Javalin.create().start(settings.port());
    }
}
