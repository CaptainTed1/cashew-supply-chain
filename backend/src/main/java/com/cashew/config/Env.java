package com.cashew.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Central access point for externalized configuration, shared by every {@code @Configuration} class
 * so env-var handling lives in one place.
 *
 * <p>Each value is resolved with the following precedence:
 *
 * <ol>
 *   <li>an OS / process environment variable (wins, so production can override);
 *   <li>a matching key in a {@code .env} file in the working directory (optional, intended for
 *       local development);
 *   <li>the supplied default.
 * </ol>
 *
 * The {@code .env} file is git-ignored; see {@code .env.example} for the full list of supported
 * keys.
 */
public final class Env {

  private static final Logger log = LoggerFactory.getLogger(Env.class);
  private static final Map<String, String> DOT_ENV = loadDotEnv(Path.of(".env"));

  private Env() {}

  /** Returns the resolved value, or {@code null} when unset or blank. */
  public static String find(String key) {
    String value = System.getenv(key);
    if (value == null || value.isBlank()) {
      value = DOT_ENV.get(key);
    }
    return value == null || value.isBlank() ? null : value.trim();
  }

  public static String get(String key, String defaultValue) {
    String value = find(key);
    return value == null ? defaultValue : value;
  }

  public static int getInt(String key, int defaultValue) {
    return parse(key, defaultValue, Integer::parseInt);
  }

  public static long getLong(String key, long defaultValue) {
    return parse(key, defaultValue, Long::parseLong);
  }

  /** Splits a comma-separated value into a trimmed, non-empty list. */
  public static List<String> getList(String key, List<String> defaultValue) {
    String value = find(key);
    if (value == null) {
      return defaultValue;
    }
    return Arrays.stream(value.split(","))
        .map(String::trim)
        .filter(part -> !part.isEmpty())
        .toList();
  }

  private static <T> T parse(String key, T defaultValue, Function<String, T> parser) {
    String value = find(key);
    if (value == null) {
      return defaultValue;
    }
    try {
      return parser.apply(value);
    } catch (NumberFormatException ex) {
      log.warn("Invalid number for {} ('{}'); using default {}", key, value, defaultValue);
      return defaultValue;
    }
  }

  private static Map<String, String> loadDotEnv(Path envFile) {
    Map<String, String> values = new HashMap<>();
    if (!Files.isRegularFile(envFile)) {
      return values;
    }
    try {
      for (String raw : Files.readAllLines(envFile, StandardCharsets.UTF_8)) {
        String line = raw.trim();
        if (line.isEmpty() || line.startsWith("#")) {
          continue;
        }
        if (line.startsWith("export ")) {
          line = line.substring("export ".length()).trim();
        }
        int eq = line.indexOf('=');
        if (eq <= 0) {
          continue;
        }
        String key = line.substring(0, eq).trim();
        values.put(key, stripQuotes(line.substring(eq + 1).trim()));
      }
    } catch (IOException ex) {
      // A missing or unreadable .env must never crash startup: callers
      // still fall back to OS env vars and then to their defaults.
      log.warn("Could not read .env file: {}", ex.getMessage());
    }
    return values;
  }

  private static String stripQuotes(String value) {
    boolean quoted =
        value.length() >= 2
            && ((value.startsWith("\"") && value.endsWith("\""))
                || (value.startsWith("'") && value.endsWith("'")));
    return quoted ? value.substring(1, value.length() - 1) : value;
  }
}
