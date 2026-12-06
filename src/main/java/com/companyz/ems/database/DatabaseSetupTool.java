package com.companyz.ems.database;

import java.io.IOException;
import java.sql.SQLException;

public final class DatabaseSetupTool {

  private DatabaseSetupTool() {}

  public static void main(String[] args) {

    try {

      if (args.length == 0) {

        printUsage();

        return;
      }

      switch (args[0]) {
        case "setup" -> {
          if (args.length != 2) {

            printUsage();
            System.exit(1);
            return;
          }

          setup(args[1]);
        }

        case "validate" -> {
          if (args.length != 1) {

            printUsage();
            System.exit(1);
            return;
          }

          validate();
        }

        default -> {
          printUsage();
          System.exit(1);
        }
      }

    } catch (SQLException exception) {

      System.err.println("Database setup failed: " + exception.getMessage());

      System.err.printf(
          "SQLState: %s, error code: %d%n", exception.getSQLState(), exception.getErrorCode());

      System.exit(1);

    } catch (IOException exception) {

      System.err.println("Could not read database schema files.");

      System.err.println("Run the setup tool from the repository root.");

      System.exit(1);

    } catch (IllegalArgumentException | IllegalStateException exception) {

      System.err.println(exception.getMessage());

      System.exit(1);
    }
  }

  private static void setup(String databaseName) throws SQLException, IOException {

    var configuration = DatabaseConfiguration.load();

    var initializer = new DatabaseInitializer(configuration.setupDatabase());

    initializer.initialize(databaseName);
  }

  private static void validate() throws SQLException {

    var database = DatabaseConfiguration.load().runtimeDatabase();

    try (var connection = database.openConnection()) {

      SchemaValidator.validate(connection);

      System.out.println("Database schema is valid: " + connection.getCatalog());
    }
  }

  private static void printUsage() {

    System.out.println(
        """
        Company Z Database Setup

        Usage:

          setup <databaseName>
          validate

        Configuration:

          database.properties

        Optional environment overrides:

          COMPANYZ_DB_URL
          COMPANYZ_DB_USER
          COMPANYZ_DB_PASSWORD
          COMPANYZ_SETUP_USER
          COMPANYZ_SETUP_PASSWORD
          COMPANYZ_DB_AUTO_SETUP
        """);
  }
}
