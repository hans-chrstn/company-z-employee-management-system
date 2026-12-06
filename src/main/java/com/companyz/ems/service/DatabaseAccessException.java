package com.companyz.ems.service;

import java.sql.SQLException;

public final class DatabaseAccessException extends IllegalArgumentException {

  private DatabaseAccessException(String message, SQLException cause) {

    super(message, cause);
  }

  public static DatabaseAccessException from(String operation, SQLException cause) {

    System.err.printf(
        "%s failed. SQLState: %s, error code: %d%n",
        operation, cause.getSQLState(), cause.getErrorCode());

    String state = cause.getSQLState();

    String message;

    if (state != null && state.startsWith("08")) {

      message = "The database connection is unavailable. " + "Check your connection and try again.";

    } else if (cause.getErrorCode() == 1213 || cause.getErrorCode() == 1205) {

      message =
          "The database is busy or another operation "
              + "changed the records. Refresh and try again.";

    } else if (state != null && state.startsWith("23")) {

      message = "The operation conflicts with existing database records.";

    } else {

      message = operation + " failed. " + "Check the database configuration or contact HR.";
    }

    return new DatabaseAccessException(message, cause);
  }
}
