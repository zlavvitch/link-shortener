
package ru.mifi.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigManager {

    private final Properties properties = new Properties();

    public ConfigManager() {
        try (InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "Файл application.properties не найден"
                );
            }

            properties.load(input);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Не удалось загрузить конфигурацию", e
            );
        }
    }

    public int getDefaultTtlSeconds() {
        return getPositiveInt("link.default-ttl-seconds");
    }

    public int getDefaultClickLimit() {
        return getPositiveInt("link.default-click-limit");
    }

    public int getShortCodeLength() {
        return getPositiveInt("link.short-code-length");
    }

    public int getCleanupIntervalSeconds() {
        return getPositiveInt("link.cleanup-interval-seconds");
    }

    public String getLinksFile() {
        return getRequiredProperty("storage.file");
    }

    public String getUsersFile() {
        return getRequiredProperty("storage.users-file");
    }

    private int getPositiveInt(String key) {
        try {
            int value = Integer.parseInt(getRequiredProperty(key));

            if (value <= 0) {
                throw new IllegalStateException(
                        "Параметр " + key + " должен быть положительным"
                );
            }

            return value;

        } catch (NumberFormatException e) {
            throw new IllegalStateException(
                    "Некорректное числовое значение: " + key, e
            );
        }
    }

    private String getRequiredProperty(String key) {
        String value = properties.getProperty(key);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Не задан параметр конфигурации: " + key
            );
        }

        return value.trim();
    }
}
