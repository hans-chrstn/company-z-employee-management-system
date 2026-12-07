package com.companyz.ems.database;

import com.companyz.ems.repository.UserRepository;
import com.companyz.ems.security.AuthenticationService;
import com.companyz.ems.security.PasswordHasher;
import com.companyz.ems.security.Role;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;

public final class InitialSetupService {

  public record State(boolean administratorSetupRequired, boolean demoDataAvailable) {}

  private final Database database;

  public InitialSetupService(Database database) {

    this.database = Objects.requireNonNull(database);
  }

  public State inspect() throws SQLException {

    try (var connection = database.openConnection()) {

      boolean initialized;

      try (var statement = connection.createStatement();
          var result = statement.executeQuery("SELECT userID FROM user_accounts LIMIT 1")) {

        initialized = result.next();
      }

      return new State(!initialized, !initialized && DemoData.isEmpty(connection));
    }
  }

  public void createAdministrator(String username, char[] password, boolean includeDemoData)
      throws SQLException {

    var session = AuthenticationService.validateNewAccount(username, password, Role.HR_ADMIN, null);

    var hash = PasswordHasher.hash(password);

    try (var connection = database.openConnection()) {

      connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

      connection.setAutoCommit(false);

      try {

        try (var statement = connection.createStatement();
            var result = statement.executeQuery("SELECT userID FROM user_accounts FOR UPDATE")) {

          if (result.next()) {

            throw new IllegalArgumentException(
                "Initial administrator setup has already been completed.");
          }
        }

        boolean empty = DemoData.isEmpty(connection);

        if (includeDemoData && !empty) {

          throw new IllegalArgumentException(
              "Existing database records cannot be replaced with demonstration data.");
        }

        if (empty) {

          DemoData.initialize(connection, includeDemoData);
        }

        UserRepository.insert(connection, session, hash);

        connection.commit();

      } catch (SQLException | RuntimeException exception) {

        try {

          connection.rollback();

        } catch (SQLException rollbackFailure) {

          exception.addSuppressed(rollbackFailure);
        }

        throw exception;
      }
    }
  }
}
