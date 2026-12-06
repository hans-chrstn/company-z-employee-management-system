package com.companyz.ems.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;

public final class Database {

  private final String url;
  private final String username;
  private final String password;

  public Database(String url, String username, String password) {

    this.url = Objects.requireNonNull(url);
    this.username = Objects.requireNonNull(username);
    this.password = Objects.requireNonNull(password);

    if (url.isBlank() || username.isBlank()) {
      throw new IllegalArgumentException("Invalid database configuration.");
    }

    if (!url.startsWith("jdbc:mysql://")) {
      throw new IllegalArgumentException("A MySQL JDBC URL is required.");
    }
  }

  public static Database fromEnvironment() {
    return new Database(
        requireEnvironment("COMPANYZ_DB_URL"),
        requireEnvironment("COMPANYZ_DB_USER"),
        requireEnvironment("COMPANYZ_DB_PASSWORD"));
  }

  public Connection openConnection() throws SQLException {

    return DriverManager.getConnection(url, username, password);
  }

  public boolean isAvailable() throws SQLException {

    try (var connection = openConnection()) {
      return connection.isValid(5);
    }
  }

  private static String requireEnvironment(String name) {
    var value = System.getenv(name);

    if (value == null || value.isBlank()) {
      throw new IllegalStateException("Missing environment variable: " + name);
    }

    return value;
  }
}
