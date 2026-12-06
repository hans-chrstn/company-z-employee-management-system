package com.companyz.ems.repository;

import com.companyz.ems.database.Database;
import com.companyz.ems.security.Role;
import com.companyz.ems.security.UserSession;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Objects;
import java.util.Optional;

public final class UserRepository {

  public record Account(UserSession session, String passwordHash, boolean enabled) {}

  private final Database database;

  public UserRepository(Database database) {

    this.database = Objects.requireNonNull(database);
  }

  public Optional<Account> findByUsername(String username) throws SQLException {

    String sql =
        """
        SELECT username, password_hash, role, empID, enabled
        FROM user_accounts
        WHERE username = ?
        """;

    try (var connection = database.openConnection();
        var statement = connection.prepareStatement(sql)) {

      statement.setString(1, username);

      try (var result = statement.executeQuery()) {

        if (!result.next()) {

          return Optional.empty();
        }

        var session =
            new UserSession(
                result.getString("username"),
                Role.valueOf(result.getString("role")),
                result.getObject("empID", Integer.class));

        return Optional.of(
            new Account(session, result.getString("password_hash"), result.getBoolean("enabled")));
      }
    }
  }

  public void insert(UserSession session, String passwordHash) throws SQLException {

    try (var connection = database.openConnection()) {

      insert(connection, session, passwordHash);
    }
  }

  public static void insert(Connection connection, UserSession session, String passwordHash)
      throws SQLException {

    Objects.requireNonNull(connection);
    Objects.requireNonNull(session);
    Objects.requireNonNull(passwordHash);

    String sql =
        """
        INSERT INTO user_accounts (
            username,
            password_hash,
            role,
            empID
        )
        VALUES (?, ?, ?, ?)
        """;

    try (var statement = connection.prepareStatement(sql)) {

      statement.setString(1, session.username());
      statement.setString(2, passwordHash);
      statement.setString(3, session.role().name());

      if (session.employeeId() == null) {

        statement.setNull(4, Types.INTEGER);

      } else {

        statement.setInt(4, session.employeeId());
      }

      statement.executeUpdate();
    }
  }
}
