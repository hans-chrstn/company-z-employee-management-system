package com.companyz.ems.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

final class DemoData {

  private static final List<String> DATA_TABLES =
      List.of(
          "employees",
          "cities",
          "states",
          "division",
          "job_titles",
          "addresses",
          "demographics",
          "employee_division",
          "employee_job_titles",
          "payroll");

  private DemoData() {}

  static boolean isEmpty(Connection connection) throws SQLException {

    for (var table : DATA_TABLES) {

      try (var statement = connection.createStatement();
          var result = statement.executeQuery("SELECT 1 FROM " + table + " LIMIT 1")) {

        if (result.next()) {

          return false;
        }
      }
    }

    return true;
  }

  static void initialize(Connection connection, boolean includeDemoEmployee) throws SQLException {

    if (!isEmpty(connection)) {

      throw new IllegalArgumentException(
          "Demonstration initialization requires an empty database.");
    }

    try (var statement = connection.createStatement()) {

      statement.executeUpdate(
          """
          INSERT INTO division (
              divID, Name, city, addressLine1,
              state, country, postalCode
          )
          VALUES
              (1, 'HR', 'Example City', '100 Example Street',
               'GA', 'USA', '30301'),
              (2, 'Systems', 'Example City', '100 Example Street',
               'GA', 'USA', '30301'),
              (3, 'Marketing', 'Example City', '100 Example Street',
               'GA', 'USA', '30301')
          """);

      statement.executeUpdate(
          """
          INSERT INTO job_titles (job_titleID, job_title)
          VALUES
              (1, 'HR specialist'),
              (2, 'Software engineer'),
              (3, 'Marketing associate')
          """);
    }

    if (!includeDemoEmployee) {

      return;
    }

    int cityId =
        insertGenerated(connection, "INSERT INTO cities (cityName) VALUES ('Example City')");

    int stateId = insertGenerated(connection, "INSERT INTO states (abbreviation) VALUES ('GA')");

    int employeeId;

    try (var statement =
        connection.prepareStatement(
            """
            INSERT INTO employees (
                Fname, Lname, email, HireDate, Salary, SSN
            )
            VALUES (
                'Sample', 'Employee',
                'sample@example.invalid',
                ?, 50000.00, '999-99-9001'
            )
            """,
            Statement.RETURN_GENERATED_KEYS)) {

      statement.setObject(1, LocalDate.now().minusDays(30));

      statement.executeUpdate();

      employeeId = generatedId(statement);
    }

    try (var statement =
        connection.prepareStatement(
            """
            INSERT INTO addresses (
                empID, street, cityID, stateID, zip
            )
            VALUES (?, '100 Example Street', ?, ?, '30301')
            """)) {

      statement.setInt(1, employeeId);
      statement.setInt(2, cityId);
      statement.setInt(3, stateId);

      statement.executeUpdate();
    }

    try (var statement =
        connection.prepareStatement(
            """
            INSERT INTO demographics (
                empID, DOB, mobile_phone,
                emergency_contact_name, emergency_contact_mobile
            )
            VALUES (
                ?, '1995-01-01', '404-555-0100',
                'Sample Contact', '404-555-0101'
            )
            """)) {

      statement.setInt(1, employeeId);

      statement.executeUpdate();
    }

    try (var statement =
        connection.prepareStatement(
            """
            INSERT INTO employee_division (empid, divID)
            VALUES (?, 2)
            """)) {

      statement.setInt(1, employeeId);

      statement.executeUpdate();
    }

    try (var statement =
        connection.prepareStatement(
            """
            INSERT INTO employee_job_titles (empID, job_titleID)
            VALUES (?, 2)
            """)) {

      statement.setInt(1, employeeId);

      statement.executeUpdate();
    }

    try (var statement =
        connection.prepareStatement(
            """
            INSERT INTO payroll (
                pay_date, earnings, fed_tax, fed_med,
                fed_SS, state_tax, retire_401k, health_care, empID
            )
            VALUES (?, 2000.00, 200.00, 29.00,
                    124.00, 80.00, 100.00, 50.00, ?)
            """)) {

      for (var date : List.of(LocalDate.now().minusDays(14), LocalDate.now())) {

        statement.setObject(1, date);
        statement.setInt(2, employeeId);

        statement.executeUpdate();
      }
    }
  }

  private static int insertGenerated(Connection connection, String sql) throws SQLException {

    try (var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

      statement.executeUpdate();

      return generatedId(statement);
    }
  }

  private static int generatedId(java.sql.PreparedStatement statement) throws SQLException {

    try (var keys = statement.getGeneratedKeys()) {

      if (!keys.next()) {

        throw new SQLException("Database did not return a generated ID.");
      }

      return keys.getInt(1);
    }
  }
}
