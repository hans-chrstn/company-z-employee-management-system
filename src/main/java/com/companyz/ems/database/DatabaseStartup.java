package com.companyz.ems.database;

import java.io.IOException;
import java.sql.SQLException;

public final class DatabaseStartup {

  private DatabaseStartup() {}

  public static Database open() throws SQLException {

    return open(DatabaseConfiguration.load());
  }

  public static Database open(DatabaseConfiguration configuration) throws SQLException {

    var database = configuration.runtimeDatabase();

    try {

      validate(database);

      return database;

    } catch (SQLException exception) {

      if (!configuration.autoSetupEnabled() || !canAttemptSetup(exception)) {

        throw exception;
      }
    }

    String databaseName = configuration.databaseName();

    if ("employeeData".equalsIgnoreCase(databaseName)) {

      throw new SQLException("Automatic setup cannot modify the original employeeData database.");
    }

    var initializer = new DatabaseInitializer(configuration.setupDatabase());

    try {

      initializer.initialize(databaseName);

    } catch (IOException exception) {

      throw new SQLException("Could not read the database schema files.", exception);
    }

    validate(database);

    return database;
  }

  private static void validate(Database database) throws SQLException {

    try (var connection = database.openConnection()) {

      SchemaValidator.validate(connection);
    }
  }

  private static boolean canAttemptSetup(SQLException exception) {

    if (exception.getErrorCode() == 1049) {

      return true;
    }

    var message = exception.getMessage();

    return message != null && message.startsWith("Incompatible schema [");
  }
}
