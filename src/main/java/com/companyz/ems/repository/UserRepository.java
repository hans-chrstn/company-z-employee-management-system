package com.companyz.ems.repository;

import com.companyz.ems.database.Database;
import com.companyz.ems.security.Role;
import com.companyz.ems.security.UserSession;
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

        var role = Role.valueOf(result.getString("role"));

        var employeeId = result.getObject("empID", Integer.class);

        var session = new UserSession(result.getString("username"), role, employeeId);

        return Optional.of(
            new Account(session, result.getString("password_hash"), result.getBoolean("enabled")));
      }
    }
  }

  public void insert(UserSession session, String passwordHash) throws SQLException {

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

    try (var connection = database.openConnection();
        var statement = connection.prepareStatement(sql)) {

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
