package com.companyz.ems.database;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.regex.Pattern;

final class DatabaseConfiguration {

  private static final Path CONFIG_FILE = Path.of("database.properties");

  private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/employeeData_dev";

  private static final Pattern DATABASE_URL =
      Pattern.compile(
          "^jdbc:mysql://([^/?#,@]+)/" + "([A-Za-z][A-Za-z0-9_]{0,63})" + "(\\?[^#]*)?$");

  private final Properties properties;

  private DatabaseConfiguration(Properties properties) {

    this.properties = properties;
  }

  static DatabaseConfiguration load() {

    var properties = new Properties();

    if (Files.exists(CONFIG_FILE)) {

      try (var reader = Files.newBufferedReader(CONFIG_FILE, StandardCharsets.UTF_8)) {

        properties.load(reader);

      } catch (IOException exception) {

        throw new IllegalStateException("Could not read database.properties.", exception);
      }
    }

    return new DatabaseConfiguration(properties);
  }

  Database runtimeDatabase() {

    return new Database(url(), username(), password());
  }

  Database setupDatabase() {

    var setupUser = value("COMPANYZ_SETUP_USER", "db.setupUser", null);

    var setupPassword = value("COMPANYZ_SETUP_PASSWORD", "db.setupPassword", null);

    if (setupUser == null && setupPassword == null) {

      setupUser = username();
      setupPassword = password();
    }

    if (setupUser == null
        || setupUser.isBlank()
        || setupPassword == null
        || setupPassword.isBlank()) {

      throw new IllegalStateException("Database setup credentials are incomplete.");
    }

    return new Database(serverUrl(), setupUser, setupPassword);
  }

  String databaseName() {

    var matcher = DATABASE_URL.matcher(url());

    if (!matcher.matches()) {

      throw new IllegalArgumentException(
          "Automatic setup requires a single-host MySQL URL " + "with an explicit database name.");
    }

    return matcher.group(2);
  }

  private String serverUrl() {

    var matcher = DATABASE_URL.matcher(url());

    if (!matcher.matches()) {

      throw new IllegalArgumentException("Invalid database URL for automatic setup.");
    }

    var authority = matcher.group(1);

    var options = matcher.group(3);

    return "jdbc:mysql://" + authority + "/" + (options == null ? "" : options);
  }

  boolean autoSetupEnabled() {

    var setting = value("COMPANYZ_DB_AUTO_SETUP", "db.autoSetup", "true");

    if ("true".equalsIgnoreCase(setting)) {
      return true;
    }

    if ("false".equalsIgnoreCase(setting)) {
      return false;
    }

    throw new IllegalArgumentException("db.autoSetup must be true or false.");
  }

  private String url() {

    return value("COMPANYZ_DB_URL", "db.url", DEFAULT_URL).strip();
  }

  private String username() {

    return required("COMPANYZ_DB_USER", "db.user").strip();
  }

  private String password() {

    return required("COMPANYZ_DB_PASSWORD", "db.password");
  }

  private String required(String environmentName, String propertyName) {

    var result = value(environmentName, propertyName, null);

    if (result == null || result.isBlank()) {

      throw new IllegalStateException("Configure " + propertyName + " in database.properties.");
    }

    return result;
  }

  private String value(String environmentName, String propertyName, String fallback) {

    var environment = System.getenv(environmentName);

    if (environment != null) {

      return environment;
    }

    return properties.getProperty(propertyName, fallback);
  }
}
