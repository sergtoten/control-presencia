package software.ulpgc.presencia;

import java.io.File;
import java.time.ZoneId;

record Settings(int port, String dbUrl, String dbUser, String dbPassword, File lakeDir,
                String organizationUrl, String clockUrl, String scheduleUrl, ZoneId zone) {

    static Settings fromEnvironment() {
        return new Settings(
                Integer.parseInt(envOrDefault("PORT", "8087")),
                requiredEnv("DB_URL"),
                requiredEnv("DB_USER"),
                requiredEnv("DB_PASSWORD"),
                new File(envOrDefault("LAKE_DIR", "lake")),
                requiredEnv("ORGANIZATION_URL"),
                requiredEnv("CLOCK_URL"),
                requiredEnv("SCHEDULE_URL"),
                ZoneId.of(envOrDefault("TIME_ZONE", "Atlantic/Canary")));
    }

    private static String envOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value != null ? value : defaultValue;
    }

    private static String requiredEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new IllegalStateException("Falta la variable de entorno " + name);
        return value;
    }
}
