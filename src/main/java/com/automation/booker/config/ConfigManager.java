package com.automation.booker.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigManager {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = ConfigManager.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IllegalStateException("No se encontró config.properties en el classpath");
            }
            PROPERTIES.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Error cargando config.properties", e);
        }
    }

    private ConfigManager() {}

    private static String get(String key, String envVar) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isBlank()) {
            return sysProp.trim();
        }
        String env = System.getenv(envVar);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return PROPERTIES.getProperty(key, "").trim();
    }

    public static String getBaseUrl() {
        return get("base.url", "BOOKER_BASE_URL");
    }

    public static String getAuthUsername() {
        return get("auth.username", "BOOKER_USERNAME");
    }

    public static String getAuthPassword() {
        return get("auth.password", "BOOKER_PASSWORD");
    }

    public static int getTimeoutMs() {
        return Integer.parseInt(get("http.timeout.ms", "BOOKER_TIMEOUT_MS"));
    }

    public static String getReportPath() {
        return get("report.path", "BOOKER_REPORT_PATH");
    }

    public static boolean isRelaxedHttps() {
        return Boolean.parseBoolean(get("relaxed.https", "BOOKER_RELAXED_HTTPS"));
    }
}
