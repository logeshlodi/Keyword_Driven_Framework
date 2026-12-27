package io.github.logeshlodi.keyworddriven.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

import io.github.logeshlodi.keyworddriven.constants.Constants;

/**
 * Settings for a run, looked up in this order (first match wins):
 * <ol>
 *   <li>a JVM system property, for example {@code -Dkdf.headless=true}</li>
 *   <li>an environment variable, for example {@code KDF_HEADLESS=true}</li>
 *   <li>{@code kdf.properties} on the classpath</li>
 *   <li>the default in this class</li>
 * </ol>
 *
 * <p>Why: the workbook describes <em>what</em> to test. Where and how to run it (browser,
 * headless, Grid URL) changes per machine and per pipeline, so it must not be hard-coded.
 * Real secrets belong in environment variables or a vault, never in the workbook or in Git.
 */
public final class FrameworkConfig {

    public static final String BROWSER = "kdf.browser";
    public static final String HEADLESS = "kdf.headless";
    public static final String TIMEOUT_SECONDS = "kdf.timeoutSeconds";
    public static final String REMOTE_URL = "kdf.remoteUrl";
    public static final String WORKBOOK = "kdf.workbook";
    public static final String TAGS = "kdf.tags";
    public static final String TEST_CASE = "kdf.testCase";
    public static final String EVIDENCE_DIR = "kdf.evidenceDir";

    private final Map<String, String> systemProperties;
    private final Map<String, String> environment;
    private final Properties fileProperties;

    private FrameworkConfig(Map<String, String> systemProperties, Map<String, String> environment,
            Properties fileProperties) {
        this.systemProperties = Map.copyOf(systemProperties);
        this.environment = Map.copyOf(environment);
        this.fileProperties = fileProperties;
    }

    /** Reads the real system properties, environment variables and {@code kdf.properties}. */
    public static FrameworkConfig load() {
        Properties file = new Properties();
        try (InputStream in = FrameworkConfig.class.getResourceAsStream("/kdf.properties")) {
            if (in != null) {
                file.load(in);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read kdf.properties", e);
        }
        Map<String, String> system = new HashMap<>();
        System.getProperties().forEach((key, value) -> system.put(String.valueOf(key), String.valueOf(value)));
        return new FrameworkConfig(system, System.getenv(), file);
    }

    /** Builds a config from plain values; used by tests so they never change global state. */
    public static FrameworkConfig of(Map<String, String> systemProperties, Map<String, String> environment,
            Properties fileProperties) {
        return new FrameworkConfig(systemProperties, environment, fileProperties);
    }

    /** The value for a key, or empty when no source sets it to a non-blank value. */
    public Optional<String> get(String key) {
        String environmentKey = key.toUpperCase(Locale.ROOT).replace('.', '_');
        for (String value : new String[] {systemProperties.get(key), environment.get(environmentKey),
                fileProperties.getProperty(key)}) {
            if (value != null && !value.isBlank()) {
                return Optional.of(value.trim());
            }
        }
        return Optional.empty();
    }

    /** A browser that replaces the openBrowser step's Test Data, for example chrome in CI. */
    public Optional<String> browserOverride() {
        return get(BROWSER);
    }

    public boolean headless() {
        return get(HEADLESS).map(Boolean::parseBoolean).orElse(false);
    }

    /** How long explicit waits wait for an element; 10 seconds unless set. */
    public Duration timeout() {
        return Duration.ofSeconds(get(TIMEOUT_SECONDS).map(Long::parseLong).orElse(10L));
    }

    /** Selenium Grid or cloud URL; empty means start the browser on this machine. */
    public Optional<URL> remoteUrl() {
        return get(REMOTE_URL).map(value -> {
            try {
                return URI.create(value).toURL();
            } catch (IllegalArgumentException | java.net.MalformedURLException e) {
                throw new IllegalArgumentException(REMOTE_URL + " is not a valid URL: " + value, e);
            }
        });
    }

    public Path workbook() {
        return get(WORKBOOK).map(Path::of).orElse(Constants.DEFAULT_WORKBOOK);
    }

    /**
     * Tags to run, for example {@code -Dkdf.tags=smoke}; a case runs when it has any of them.
     * Empty means every case whose Run column is Y.
     */
    public Set<String> tags() {
        return list(TAGS);
    }

    /** Test case IDs to run, for example {@code -Dkdf.testCase=PRAC_03}; empty means all. */
    public Set<String> testCaseIds() {
        return list(TEST_CASE);
    }

    /** Where screenshots and page sources of failed cases go. */
    public Path evidenceDir() {
        return get(EVIDENCE_DIR).map(Path::of).orElse(Path.of("target", "evidence"));
    }

    private Set<String> list(String key) {
        return get(key).map(value -> Arrays.stream(value.split(","))
                .map(item -> item.trim().toLowerCase(Locale.ROOT))
                .filter(item -> !item.isEmpty())
                .collect(Collectors.toUnmodifiableSet()))
                .orElse(Set.of());
    }
}
