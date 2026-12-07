package com.companyz.ems.database;

import java.sql.SQLException;

public final class SetupErrors {

  private SetupErrors() {}

  public static String describe(Throwable failure) {

    if (failure instanceof SQLException error) {

      System.err.printf(
          "Database setup error. SQLState: %s, code: %d%n",
          error.getSQLState(), error.getErrorCode());

      String state = error.getSQLState();

      return switch (error.getErrorCode()) {
        case 1045 -> "MySQL rejected your username or password.";

        case 1044, 1142, 1227 -> "Your MySQL account does not have the required permissions.";

        case 1049 -> "The database does not exist. Enable automatic setup.";

        default -> {
          if (state != null && state.startsWith("08")) {

            yield "Cannot connect to MySQL. Check the server, host and port.";
          }

          var message = error.getMessage();

          if (message != null
              && (message.startsWith("Incompatible schema [")
                  || message.startsWith("Automatic setup cannot modify"))) {

            yield message;
          }

          yield "Database initialization or validation failed.";
        }
      };
    }

    if (failure instanceof IllegalArgumentException || failure instanceof IllegalStateException) {

      return failure.getMessage();
    }

    if (failure instanceof java.io.IOException) {

      return "Could not save database.properties. Check directory permissions.";
    }

    return "Setup could not be completed. Please try again.";
  }
}
