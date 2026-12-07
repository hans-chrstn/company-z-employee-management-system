package com.companyz.ems.database;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class DatabaseInitializer {

  private static final List<String> SCHEMA_FILES =
      List.of("/database/000_initial_schema.sql", "/database/001_user_accounts.sql");

  private final Database server;

  public DatabaseInitializer(Database server) {
    this.server = Objects.requireNonNull(server);
  }

  public void initialize(String databaseName) throws SQLException, IOException {

    validateDatabaseName(databaseName);

    var schema = readSchema();

    try (var connection = server.openConnection()) {

      createDatabase(connection, databaseName);

      connection.setCatalog(databaseName);

      System.out.println("Checking existing schema...");

      SchemaValidator.validateExisting(connection);

      System.out.println("Creating missing tables...");

      executeSchema(connection, schema);

      SchemaValidator.validateExisting(connection);

      enableGeneratedEmployeeIds(connection);

      System.out.println("Validating completed schema...");

      SchemaValidator.validate(connection);

      verifyEmployeeReferences(connection);

      System.out.println("Database is ready: " + databaseName);
    }
  }

  private static List<String> readSchema() throws IOException {

    var statements = new ArrayList<String>();

    for (var path : SCHEMA_FILES) {

      try (var input = DatabaseInitializer.class.getResourceAsStream(path)) {

        if (input == null) {

          throw new IOException("Missing bundled database schema: " + path);
        }

        var content = new String(input.readAllBytes(), StandardCharsets.UTF_8);

        for (var statement : content.split(";")) {

          var sql = statement.strip();

          if (!sql.isEmpty()) {

            statements.add(sql);
          }
        }
      }
    }

    return List.copyOf(statements);
  }

  private static void createDatabase(Connection connection, String databaseName)
      throws SQLException {

    String sql =
        """
        CREATE DATABASE IF NOT EXISTS `%s`
        CHARACTER SET utf8mb4
        COLLATE utf8mb4_0900_ai_ci
        """
            .formatted(databaseName);

    try (var statement = connection.createStatement()) {

      statement.executeUpdate(sql);
    }
  }

  private static void executeSchema(Connection connection, List<String> schema)
      throws SQLException {

    try (var statement = connection.createStatement()) {

      for (var sql : schema) {
        statement.executeUpdate(sql);
      }
    }
  }

  private static void enableGeneratedEmployeeIds(Connection connection) throws SQLException {

    if (SchemaValidator.isAutoIncrement(connection, "employees", "empID")) {

      return;
    }

    System.out.println("Migrating employees.empID to AUTO_INCREMENT...");

    verifyPositiveEmployeeIds(connection);

    verifyEmployeeReferences(connection);

    try (var statement = connection.createStatement()) {

      statement.execute("SET SESSION FOREIGN_KEY_CHECKS = 0");

      try {

        statement.executeUpdate(
            """
            ALTER TABLE employees
            MODIFY COLUMN empID INT NOT NULL AUTO_INCREMENT
            """);

      } finally {

        statement.execute("SET SESSION FOREIGN_KEY_CHECKS = 1");
      }
    }

    if (!SchemaValidator.isAutoIncrement(connection, "employees", "empID")) {

      throw new SQLException("Employee ID migration did not complete.");
    }

    verifyEmployeeReferences(connection);

    System.out.println("Employee IDs are now generated automatically.");
  }

  private static void verifyPositiveEmployeeIds(Connection connection) throws SQLException {

    String sql =
        """
        SELECT COUNT(*)
        FROM employees
        WHERE empID <= 0
        """;

    try (var statement = connection.createStatement();
        var result = statement.executeQuery(sql)) {

      result.next();

      if (result.getLong(1) != 0) {

        throw new SQLException(
            "Cannot migrate employee IDs: " + "non-positive employee IDs exist.");
      }
    }
  }

  private static void verifyEmployeeReferences(Connection connection) throws SQLException {

    String sql =
        """
        SELECT 'addresses' AS table_name,
               COUNT(*) AS orphan_count
        FROM addresses a
        LEFT JOIN employees e ON e.empID = a.empID
        WHERE e.empID IS NULL

        UNION ALL

        SELECT 'demographics', COUNT(*)
        FROM demographics d
        LEFT JOIN employees e ON e.empID = d.empID
        WHERE e.empID IS NULL

        UNION ALL

        SELECT 'employee_division', COUNT(*)
        FROM employee_division d
        LEFT JOIN employees e ON e.empID = d.empid
        WHERE e.empID IS NULL

        UNION ALL

        SELECT 'employee_job_titles', COUNT(*)
        FROM employee_job_titles j
        LEFT JOIN employees e ON e.empID = j.empID
        WHERE e.empID IS NULL

        UNION ALL

        SELECT 'payroll', COUNT(*)
        FROM payroll p
        LEFT JOIN employees e ON e.empID = p.empID
        WHERE e.empID IS NULL

        UNION ALL

        SELECT 'user_accounts', COUNT(*)
        FROM user_accounts u
        LEFT JOIN employees e ON e.empID = u.empID
        WHERE u.empID IS NOT NULL
          AND e.empID IS NULL
        """;

    try (var statement = connection.createStatement();
        var result = statement.executeQuery(sql)) {

      while (result.next()) {

        String table = result.getString("table_name");

        long orphanCount = result.getLong("orphan_count");

        if (orphanCount != 0) {

          throw new SQLException(
              "Referential integrity violation in "
                  + table
                  + ": "
                  + orphanCount
                  + " invalid employee references.");
        }
      }
    }
  }

  private static void validateDatabaseName(String databaseName) {

    Objects.requireNonNull(databaseName);

    if (!databaseName.matches("[A-Za-z][A-Za-z0-9_]{0,63}")) {

      throw new IllegalArgumentException("Invalid database name.");
    }
  }
}
