package com.companyz.ems.repository;

import com.companyz.ems.database.Database;
import com.companyz.ems.service.EmployeeValidator;
import com.companyz.ems.ui.model.EmployeeRow;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class SalaryRepository {

  private final Database database;

  public SalaryRepository(Database database) {
    this.database = Objects.requireNonNull(database);
  }

  public void applySalaryIncreases(
      List<EmployeeRow> expectedEmployees, Map<Integer, BigDecimal> newSalaries)
      throws SQLException {

    Objects.requireNonNull(expectedEmployees);
    Objects.requireNonNull(newSalaries);

    var expected = createSalarySnapshot(expectedEmployees);
    var replacements = Map.copyOf(newSalaries);

    try (var connection = database.openConnection()) {

      connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

      connection.setAutoCommit(false);

      try {

        var current = lockCurrentSalaries(connection);

        verifySnapshot(expected, current);

        validateIncreases(current, replacements);

        updateSalaries(connection, replacements);

        connection.commit();

      } catch (SQLException | RuntimeException exception) {

        try {
          connection.rollback();

        } catch (SQLException rollbackException) {

          exception.addSuppressed(rollbackException);
        }

        throw exception;
      }
    }
  }

  private static Map<Integer, BigDecimal> createSalarySnapshot(List<EmployeeRow> employees) {

    var salaries = new HashMap<Integer, BigDecimal>();

    for (var employee : employees) {

      if (employee.id() <= 0 || employee.salary() == null) {

        throw new IllegalArgumentException("Invalid employee salary snapshot.");
      }

      if (salaries.put(employee.id(), employee.salary()) != null) {

        throw new IllegalArgumentException("Duplicate employee in salary snapshot.");
      }
    }

    return Map.copyOf(salaries);
  }

  private static Map<Integer, BigDecimal> lockCurrentSalaries(Connection connection)
      throws SQLException {

    String sql =
        """
        SELECT empID, Salary
        FROM employees
        ORDER BY empID
        FOR UPDATE
        """;

    var salaries = new HashMap<Integer, BigDecimal>();

    try (var statement = connection.prepareStatement(sql);
        var result = statement.executeQuery()) {

      while (result.next()) {

        salaries.put(result.getInt("empID"), result.getBigDecimal("Salary"));
      }
    }

    return salaries;
  }

  private static void verifySnapshot(
      Map<Integer, BigDecimal> expected, Map<Integer, BigDecimal> current) {

    if (!expected.keySet().equals(current.keySet())) {

      throw new IllegalArgumentException("Employee records changed. Generate a new preview.");
    }

    for (var entry : expected.entrySet()) {

      var currentSalary = current.get(entry.getKey());

      if (currentSalary.compareTo(entry.getValue()) != 0) {

        throw new IllegalArgumentException("Employee salaries changed. Generate a new preview.");
      }
    }
  }

  private static void validateIncreases(
      Map<Integer, BigDecimal> current, Map<Integer, BigDecimal> replacements) {

    for (var entry : replacements.entrySet()) {

      int employeeId = entry.getKey();

      var previousSalary = current.get(employeeId);

      if (previousSalary == null) {

        throw new IllegalArgumentException("Employee #" + employeeId + " was not found.");
      }

      var newSalary = entry.getValue();

      EmployeeValidator.validateSalary(newSalary);

      if (newSalary.compareTo(previousSalary) <= 0) {

        throw new IllegalArgumentException(
            "The new salary must exceed the current salary " + "for employee #" + employeeId + ".");
      }
    }
  }

  private static void updateSalaries(Connection connection, Map<Integer, BigDecimal> replacements)
      throws SQLException {

    String sql =
        """
        UPDATE employees
        SET Salary = ?
        WHERE empID = ?
        """;

    try (var statement = connection.prepareStatement(sql)) {

      for (var entry : replacements.entrySet()) {

        statement.setBigDecimal(1, entry.getValue().setScale(2));

        statement.setInt(2, entry.getKey());

        if (statement.executeUpdate() != 1) {

          throw new SQLException("Salary update failed for employee #" + entry.getKey() + ".");
        }
      }
    }
  }
}
