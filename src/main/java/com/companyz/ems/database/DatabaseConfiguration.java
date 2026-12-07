package com.companyz.ems.database;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Properties;
import java.util.regex.Pattern;

public final class DatabaseConfiguration {

  private static final Path CONFIG_FILE =
      Path.of(System.getProperty("companyz.config.path", "database.properties"));

  public static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/employeeData_dev";

  private static final Pattern DATABASE_URL =
      Pattern.compile(
          "^jdbc:mysql://"
              + "((?:[A-Za-z0-9.-]+|\\[[0-9A-Fa-f:]+\\])"
              + "(?::[0-9]{1,5})?)/"
              + "([A-Za-z][A-Za-z0-9_]{0,63})"
              + "(\\?[^#]*)?$");

  private final Properties properties;

  private final boolean environmentOverrides;

  private DatabaseConfiguration(Properties properties, boolean environmentOverrides) {

    this.properties = properties;
    this.environmentOverrides = environmentOverrides;
  }

  public static DatabaseConfiguration load() {

    var properties = new Properties();

    if (Files.exists(CONFIG_FILE)) {

      try (var reader = Files.newBufferedReader(CONFIG_FILE, StandardCharsets.UTF_8)) {

        properties.load(reader);

      } catch (IOException exception) {

        throw new IllegalStateException("Could not read database.properties.", exception);
      }
    }

    return new DatabaseConfiguration(properties, true);
  }

  public static DatabaseConfiguration fromInput(
      String url, String username, String password, boolean autoSetup) {

    var properties = new Properties();

    properties.setProperty("db.url", url.strip());
    properties.setProperty("db.user", username.strip());
    properties.setProperty("db.password", password);
    properties.setProperty("db.autoSetup", Boolean.toString(autoSetup));

    var configuration = new DatabaseConfiguration(properties, false);

    configuration.databaseName();
    configuration.runtimeDatabase();

    return configuration;
  }

  public Database runtimeDatabase() {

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

  public String databaseName() {

    var matcher = DATABASE_URL.matcher(url());

    if (!matcher.matches()) {

      throw new IllegalArgumentException("Enter a MySQL JDBC URL with an explicit database name.");
    }

    return matcher.group(2);
  }

  private String serverUrl() {

    var matcher = DATABASE_URL.matcher(url());

    if (!matcher.matches()) {

      throw new IllegalArgumentException("Invalid database URL for automatic setup.");
    }

    return "jdbc:mysql://"
        + matcher.group(1)
        + "/"
        + (matcher.group(3) == null ? "" : matcher.group(3));
  }

  public boolean autoSetupEnabled() {

    var setting = value("COMPANYZ_DB_AUTO_SETUP", "db.autoSetup", "true");

    if ("true".equalsIgnoreCase(setting)) {
      return true;
    }

    if ("false".equalsIgnoreCase(setting)) {
      return false;
    }

    throw new IllegalArgumentException("db.autoSetup must be true or false.");
  }

  public String url() {

    return value("COMPANYZ_DB_URL", "db.url", DEFAULT_URL).strip();
  }

  public String username() {

    return required("COMPANYZ_DB_USER", "db.user").strip();
  }

  private String password() {

    return required("COMPANYZ_DB_PASSWORD", "db.password");
  }

  public void save() throws IOException {

    var target = CONFIG_FILE.toAbsolutePath();

    var parent = target.getParent();

    Files.createDirectories(parent);

    Path temporary;

    if (Files.getFileStore(parent).supportsFileAttributeView("posix")) {

      temporary =
          Files.createTempFile(
              parent,
              ".companyz-",
              ".tmp",
              PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));

    } else {

      temporary = Files.createTempFile(parent, ".companyz-", ".tmp");
    }

    try {

      try (var writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {

        properties.store(writer, "Company Z local database configuration");
      }

      try {

        Files.move(
            temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);

      } catch (AtomicMoveNotSupportedException exception) {

        Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
      }

    } finally {

      Files.deleteIfExists(temporary);
    }
  }

  private String required(String environmentName, String propertyName) {

    var result = value(environmentName, propertyName, null);

    if (result == null || result.isBlank()) {

      throw new IllegalStateException("Configure " + propertyName + ".");
    }

    return result;
  }

  private String value(String environmentName, String propertyName, String fallback) {

    if (environmentOverrides) {

      var environment = System.getenv(environmentName);

      if (environment != null) {
        return environment;
      }
    }

    return properties.getProperty(propertyName, fallback);
  }
}
