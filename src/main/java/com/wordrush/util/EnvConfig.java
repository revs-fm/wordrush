package com.wordrush.util;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads key=value pairs from a .env file in the project root.
 * Call EnvConfig.load() once at startup, then EnvConfig.get("KEY").
 */
public class EnvConfig {

    private static final Map<String, String> env = new HashMap<>();
    private static boolean loaded = false;

    /** Load the .env file. Call this once from MainApp before anything else. */
    public static void load() {
        // Look for .env in the current working directory (project root when run via IntelliJ/Maven)
        String path = System.getProperty("user.dir") + "/.env";
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                // Skip empty lines and comments
                if (line.isEmpty() || line.startsWith("#")) continue;
                int eq = line.indexOf('=');
                if (eq > 0) {
                    String key   = line.substring(0, eq).trim();
                    String value = line.substring(eq + 1).trim();
                    env.put(key, value);
                }
            }
            loaded = true;
        } catch (IOException e) {
            throw new RuntimeException(
                "Could not load .env file from: " + path +
                "\nMake sure .env exists in your project root with DB_URL, DB_USER, DB_PASSWORD.", e
            );
        }
    }

    /** Get a value by key. Throws if not found so you catch misconfigurations early. */
    public static String get(String key) {
        if (!loaded) load();
        String value = env.get(key);
        if (value == null) {
            throw new RuntimeException("Missing required .env key: " + key);
        }
        return value;
    }
}
