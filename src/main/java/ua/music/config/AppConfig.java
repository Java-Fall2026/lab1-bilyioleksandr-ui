package ua.music.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;

public class AppConfig {

    private final Properties properties;

    public AppConfig(Properties properties) {
        Objects.requireNonNull(properties, "Properties must not be null");
        this.properties = new Properties();
        this.properties.putAll(properties);
    }

    public static AppConfig fromClasspath(String resourceName) throws IOException {
        Objects.requireNonNull(resourceName, "Resource name must not be null");
        Properties props = new Properties();
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (in == null) {
                throw new IllegalStateException("Configuration resource not found: " + resourceName);
            }
            props.load(in);
        }
        return new AppConfig(props);
    }

    public String getRequiredProperty(String key) {
        Objects.requireNonNull(key, "Configuration key must not be null");
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing required configuration key: " + key);
        }
        return value.trim();
    }

    public Path getRequiredPath(String key) {
        return Path.of(getRequiredProperty(key));
    }
}