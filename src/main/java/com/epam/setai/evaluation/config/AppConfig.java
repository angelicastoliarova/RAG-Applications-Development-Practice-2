package com.epam.setai.evaluation.config;

import io.github.cdimascio.dotenv.Dotenv;

public final class AppConfig {
    private static final Dotenv DOTENV = Dotenv.configure().ignoreIfMissing().load();

    private AppConfig() {}

    public static String get(String key, String defaultValue) {
        String propertyValue = System.getProperty(key);
        if (propertyValue != null && !propertyValue.isBlank()) return normalize(propertyValue);
        String envValue = System.getenv(key);
        if (envValue != null && !envValue.isBlank()) return normalize(envValue);
        String dotenvValue = DOTENV.get(key);
        if (dotenvValue != null && !dotenvValue.isBlank()) return normalize(dotenvValue);
        return defaultValue;
    }

    public static int getInt(String key, int defaultValue) {
        try { return Integer.parseInt(get(key, String.valueOf(defaultValue))); }
        catch (Exception e) { return defaultValue; }
    }

    public static double getDouble(String key, double defaultValue) {
        try { return Double.parseDouble(get(key, String.valueOf(defaultValue))); }
        catch (Exception e) { return defaultValue; }
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        return Boolean.parseBoolean(get(key, String.valueOf(defaultValue)));
    }

    private static String normalize(String value) {
        String normalized = value.trim();
        if ((normalized.startsWith("\"") && normalized.endsWith("\""))
                || (normalized.startsWith("'") && normalized.endsWith("'"))) {
            normalized = normalized.substring(1, normalized.length() - 1).trim();
        }
        return normalized;
    }
}
