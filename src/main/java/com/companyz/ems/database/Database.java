package com.companyz.ems.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Properties;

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

    return DatabaseConfiguration.load().runtimeDatabase();
  }

  public Connection openConnection() throws SQLException {

    var properties = new Properties();

    properties.setProperty("user", username);
    properties.setProperty("password", password);
    properties.setProperty("connectTimeout", "5000");
    properties.setProperty("socketTimeout", "30000");

    return DriverManager.getConnection(url, properties);
  }

  public boolean isAvailable() throws SQLException {

    try (var connection = openConnection()) {

      return connection.isValid(5);
    }
  }
}
