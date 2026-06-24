package com.example.quanlysinhvien.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;

/**
 * Automatically read the .env file in the working directory (project root) and load
 * environment variables into the Spring Environment BEFORE application.properties
 * is processed – so placeholder ${DB_PASSWORD} will be resolved correctly.
 *
 * Register at: src/main/resources/META-INF/spring.factories
 */
public class DotEnvEnvironmentPostProcessor implements EnvironmentPostProcessor {

    private static final String PROPERTY_SOURCE_NAME = "dotEnvFile";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        // Find .env file in the current directory (working directory when running Maven/IDE)
        File envFile = findEnvFile();
        if (envFile == null || !envFile.exists()) {
            System.out.println("[DotEnv] .env file not found - skipping, system environment variables will be used.");
            return;
        }

        Map<String, Object> props = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(envFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                // Skip comments and empty lines
                if (line.isEmpty() || line.startsWith("#")) continue;
                int idx = line.indexOf('=');
                if (idx < 0) continue;
                String key = line.substring(0, idx).trim();
                String value = line.substring(idx + 1).trim();
                // Remove surrounding quotes if present
                if (value.startsWith("\"") && value.endsWith("\"")) {
                    value = value.substring(1, value.length() - 1);
                } else if (value.startsWith("'") && value.endsWith("'")) {
                    value = value.substring(1, value.length() - 1);
                }
                props.put(key, value);
            }
            // Add to the list (lower priority than system env but higher than application.properties)
            environment.getPropertySources().addLast(new MapPropertySource(PROPERTY_SOURCE_NAME, props));
            System.out.println("[DotEnv] Loaded " + props.size() + " variables from .env file: " + envFile.getAbsolutePath());
        } catch (Exception e) {
            System.err.println("[DotEnv] Error reading .env file: " + e.getMessage());
        }
    }

    /** Find .env file in the current directory or parent directory (for compatibility when running from IDE or Maven). */
    private File findEnvFile() {
        // Current working directory
        File f = new File(".env");
        if (f.exists()) return f;
        // Try parent directory (sometimes IDE sets CWD to /target)
        f = new File("../.env");
        if (f.exists()) return f;
        return null;
    }
}
