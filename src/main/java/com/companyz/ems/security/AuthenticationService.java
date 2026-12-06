package com.companyz.ems.security;

import com.companyz.ems.repository.UserRepository;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class AuthenticationService {

  private final UserRepository users;

  private final String dummyHash;

  public AuthenticationService(UserRepository users) {

    this.users = Objects.requireNonNull(users);

    var dummyPassword = UUID.randomUUID().toString().toCharArray();

    try {

      dummyHash = PasswordHasher.hash(dummyPassword);

    } finally {

      Arrays.fill(dummyPassword, '\0');
    }
  }

  public Optional<UserSession> authenticate(String username, char[] password) throws SQLException {

    Objects.requireNonNull(username);
    Objects.requireNonNull(password);

    if (password.length == 0) {

      return Optional.empty();
    }

    var account = users.findByUsername(normalizeUsername(username));

    var hash = account.map(UserRepository.Account::passwordHash).orElse(dummyHash);

    boolean validPassword = PasswordHasher.verify(password, hash);

    if (!validPassword || account.isEmpty() || !account.get().enabled()) {

      return Optional.empty();
    }

    return Optional.of(account.get().session());
  }

  public void createAccount(String username, char[] password, Role role, Integer employeeId)
      throws SQLException {

    var session = validateNewAccount(username, password, role, employeeId);

    users.insert(session, PasswordHasher.hash(password));
  }

  public static UserSession validateNewAccount(
      String username, char[] password, Role role, Integer employeeId) {

    Objects.requireNonNull(username);
    Objects.requireNonNull(password);
    Objects.requireNonNull(role);

    var normalized = normalizeUsername(username);

    if (!normalized.matches("[a-z0-9][a-z0-9._-]{0,63}")) {

      throw new IllegalArgumentException(
          "Username must contain 1 to 64 letters, numbers, dots, underscores or hyphens.");
    }

    if (password.length < 15) {

      throw new IllegalArgumentException("Password must contain at least 15 characters.");
    }

    if (role == Role.HR_ADMIN && employeeId != null) {

      throw new IllegalArgumentException(
          "An HR administrator account must not have an employee ID.");
    }

    return new UserSession(normalized, role, employeeId);
  }

  private static String normalizeUsername(String username) {

    return username.strip().toLowerCase(Locale.ROOT);
  }
}
