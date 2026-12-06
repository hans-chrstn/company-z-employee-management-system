package com.companyz.ems.security;

import com.companyz.ems.database.Database;
import com.companyz.ems.repository.UserRepository;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Locale;

public final class AccountTool {

  private AccountTool() {}

  public static void main(String[] args) {

    try {
      if (args.length == 0) {
        printUsage();
        return;
      }

      var database = Database.fromEnvironment();

      var repository = new UserRepository(database);

      var authentication = new AuthenticationService(repository);

      switch (args[0]) {
        case "create" -> createAccount(authentication, args);

        case "verify" -> verifyAccount(authentication, args);

        default -> printUsage();
      }

    } catch (SQLException exception) {
      System.err.printf(
          "Database operation failed. SQLState: %s, code: %d%n",
          exception.getSQLState(), exception.getErrorCode());

      System.exit(1);

    } catch (IllegalArgumentException | IllegalStateException exception) {

      System.err.println(exception.getMessage());

      System.exit(1);
    }
  }

  private static void createAccount(AuthenticationService authentication, String[] args)
      throws SQLException {

    if (args.length < 3 || args.length > 4) {
      printUsage();
      return;
    }

    String username = args[1];

    var role = Role.valueOf(args[2].toUpperCase(Locale.ROOT));

    Integer employeeId = args.length == 4 ? Integer.valueOf(args[3]) : null;

    var console = System.console();

    if (console == null) {
      throw new IllegalStateException("Run this utility from an interactive terminal.");
    }

    var password = console.readPassword("Password: ");

    char[] confirmation = null;

    try {
      confirmation = console.readPassword("Confirm password: ");

      if (password == null || confirmation == null || !Arrays.equals(password, confirmation)) {

        throw new IllegalArgumentException("Passwords do not match.");
      }

      authentication.createAccount(username, password, role, employeeId);

      System.out.println("Account created successfully.");

    } finally {
      clearPassword(password);
      clearPassword(confirmation);
    }
  }

  private static void verifyAccount(AuthenticationService authentication, String[] args)
      throws SQLException {

    if (args.length != 2) {
      printUsage();
      return;
    }

    var console = System.console();

    if (console == null) {
      throw new IllegalStateException("Run this utility from an interactive terminal.");
    }

    var password = console.readPassword("Password: ");

    try {
      if (password == null) {
        return;
      }

      var session = authentication.authenticate(args[1], password);

      if (session.isEmpty()) {
        System.out.println("Invalid username or password.");

        return;
      }

      var user = session.get();

      System.out.println("Authentication successful.");

      System.out.println("Username: " + user.username());

      System.out.println("Role: " + user.role());

      if (user.employeeId() != null) {
        System.out.println("Employee ID: " + user.employeeId());
      }

    } finally {
      clearPassword(password);
    }
  }

  private static void clearPassword(char[] password) {
    if (password != null) {
      Arrays.fill(password, '\0');
    }
  }

  private static void printUsage() {
    System.out.println(
        """
        Usage:

          create <username> HR_ADMIN
          create <username> EMPLOYEE <employeeId>
          verify <username>
        """);
  }
}
