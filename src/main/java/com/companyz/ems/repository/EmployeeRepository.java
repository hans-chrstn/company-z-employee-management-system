package com.companyz.ems.repository;

import com.companyz.ems.database.Database;
import com.companyz.ems.service.EmployeeValidator;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.model.NewHireRow;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public final class EmployeeRepository {

  private static final String ASSIGNMENTS =
      """
      LEFT JOIN (
          SELECT ed.empid,
                 COUNT(*) AS assignment_count,
                 MAX(d.Name) AS division_name
          FROM employee_division ed
          JOIN division d ON d.divID = ed.divID
          GROUP BY ed.empid
      ) dv ON dv.empid = e.empID

      LEFT JOIN (
          SELECT ej.empID,
                 COUNT(*) AS assignment_count,
                 MAX(j.job_title) AS job_title
          FROM employee_job_titles ej
          JOIN job_titles j
              ON j.job_titleID = ej.job_titleID
          GROUP BY ej.empID
      ) jt ON jt.empID = e.empID
      """;

  private static final String EMPLOYEE_SELECT =
      """
      SELECT
          e.empID,
          e.Fname,
          e.Lname,
          e.email,
          e.HireDate,
          e.Salary,
          e.SSN,
          dm.DOB,
          dm.mobile_phone,
          dm.emergency_contact_name,
          dm.emergency_contact_mobile,
          a.street,
          a.zip,
          c.cityName,
          s.abbreviation,
          dv.division_name,
          jt.job_title,
          COALESCE(dv.assignment_count, 0)
              AS division_count,
          COALESCE(jt.assignment_count, 0)
              AS job_title_count

      FROM employees e

      LEFT JOIN demographics dm
          ON dm.empID = e.empID

      LEFT JOIN addresses a
          ON a.empID = e.empID

      LEFT JOIN cities c
          ON c.cityID = a.cityID

      LEFT JOIN states s
          ON s.stateID = a.stateID
      """
          + ASSIGNMENTS;

  private final Database database;

  public EmployeeRepository(Database database) {
    this.database = Objects.requireNonNull(database);
  }

  public List<EmployeeRow> findAll() throws SQLException {

    try (var connection = database.openConnection()) {

      return queryEmployees(connection, EMPLOYEE_SELECT + " ORDER BY e.empID");
    }
  }

  public Optional<EmployeeRow> findById(int employeeId) throws SQLException {

    try (var connection = database.openConnection()) {

      return queryEmployees(connection, EMPLOYEE_SELECT + " WHERE e.empID = ?", employeeId).stream()
          .findFirst();
    }
  }

  public List<NewHireRow> findNewHires() throws SQLException {

    String sql =
        """
        SELECT
            e.empID,
            e.Fname,
            e.Lname,
            e.HireDate,
            dv.division_name,
            jt.job_title,
            COALESCE(dv.assignment_count, 0)
                AS division_count,
            COALESCE(jt.assignment_count, 0)
                AS job_title_count
        FROM employees e
        """
            + ASSIGNMENTS
            + """
            WHERE e.HireDate IS NOT NULL
            ORDER BY e.HireDate DESC, e.empID
            """;

    var employees = new ArrayList<NewHireRow>();

    try (var connection = database.openConnection();
        var statement = connection.prepareStatement(sql);
        var result = statement.executeQuery()) {

      while (result.next()) {

        validateAssignments(result);

        employees.add(
            new NewHireRow(
                result.getInt("empID"),
                result.getString("Fname") + " " + result.getString("Lname"),
                text(result.getString("division_name")),
                text(result.getString("job_title")),
                result.getObject("HireDate", LocalDate.class)));
      }
    }

    return List.copyOf(employees);
  }

  public List<String> findDivisions() throws SQLException {

    return queryNames(
        """
        SELECT DISTINCT Name
        FROM division
        WHERE Name IS NOT NULL
          AND TRIM(Name) <> ''
        ORDER BY Name
        """);
  }

  public List<String> findJobTitles() throws SQLException {

    return queryNames(
        """
        SELECT DISTINCT job_title
        FROM job_titles
        WHERE TRIM(job_title) <> ''
        ORDER BY job_title
        """);
  }

  public int insert(EmployeeRow employee) throws SQLException {

    EmployeeValidator.validate(employee);

    return inTransaction(connection -> {
      ensureUniqueIdentifiers(connection, employee, null);

      int divisionId = resolveDivision(connection, employee.division());

      int jobTitleId = resolveJobTitle(connection, employee.jobTitle());

      int employeeId = insertEmployee(connection, employee);

      saveAddress(connection, employeeId, employee);

      saveDemographics(connection, employeeId, employee);

      saveAssignments(connection, employeeId, divisionId, jobTitleId);

      return employeeId;
    });
  }

  public void update(EmployeeRow employee) throws SQLException {

    EmployeeValidator.validate(employee);

    if (employee.id() <= 0) {
      throw new IllegalArgumentException("Invalid employee ID.");
    }

    inTransaction(connection -> {
      requireEmployee(connection, employee.id());

      queryEmployees(connection, EMPLOYEE_SELECT + " WHERE e.empID = ?", employee.id());

      ensureUniqueIdentifiers(connection, employee, employee.id());

      int divisionId = resolveDivision(connection, employee.division());

      int jobTitleId = resolveJobTitle(connection, employee.jobTitle());

      execute(
          connection,
          """
          UPDATE employees
          SET Fname = ?,
              Lname = ?,
              email = ?,
              HireDate = ?,
              Salary = ?,
              SSN = ?
          WHERE empID = ?
          """,
          employee.firstName().strip(),
          employee.lastName().strip(),
          employee.email().strip(),
          employee.hireDate(),
          employee.salary(),
          formatSsn(employee.ssn()),
          employee.id());

      saveAddress(connection, employee.id(), employee);

      saveDemographics(connection, employee.id(), employee);

      saveAssignments(connection, employee.id(), divisionId, jobTitleId);

      return null;
    });
  }

  public void delete(int employeeId) throws SQLException {

    if (employeeId <= 0) {
      throw new IllegalArgumentException("Invalid employee ID.");
    }

    inTransaction(connection -> {
      requireEmployee(connection, employeeId);

      if (exists(
          connection,
          """
          SELECT payID
          FROM payroll
          WHERE empID = ?
          LIMIT 1
          FOR UPDATE
          """,
          employeeId)) {

        throw new IllegalArgumentException(
            "This employee has historical payroll records " + "and cannot be deleted.");
      }

      execute(connection, "DELETE FROM user_accounts WHERE empID = ?", employeeId);

      execute(connection, "DELETE FROM employee_job_titles WHERE empID = ?", employeeId);

      execute(connection, "DELETE FROM employee_division WHERE empid = ?", employeeId);

      execute(connection, "DELETE FROM addresses WHERE empID = ?", employeeId);

      execute(connection, "DELETE FROM demographics WHERE empID = ?", employeeId);

      int deleted = execute(connection, "DELETE FROM employees WHERE empID = ?", employeeId);

      if (deleted != 1) {

        throw new SQLException("Employee deletion did not complete.");
      }

      return null;
    });
  }

  private int insertEmployee(Connection connection, EmployeeRow employee) throws SQLException {

    return insertGenerated(
        connection,
        """
        INSERT INTO employees (
            Fname,
            Lname,
            email,
            HireDate,
            Salary,
            SSN
        )
        VALUES (?, ?, ?, ?, ?, ?)
        """,
        employee.firstName().strip(),
        employee.lastName().strip(),
        employee.email().strip(),
        employee.hireDate(),
        employee.salary(),
        formatSsn(employee.ssn()));
  }

  private void saveAddress(Connection connection, int employeeId, EmployeeRow employee)
      throws SQLException {

    int cityId = resolveCity(connection, employee.city());

    int stateId = resolveState(connection, employee.state());

    execute(
        connection,
        """
        INSERT INTO addresses (
            empID,
            street,
            cityID,
            stateID,
            zip
        )
        VALUES (?, ?, ?, ?, ?) AS incoming

        ON DUPLICATE KEY UPDATE
            street = incoming.street,
            cityID = incoming.cityID,
            stateID = incoming.stateID,
            zip = incoming.zip
        """,
        employeeId,
        employee.street().strip(),
        cityId,
        stateId,
        employee.zip().strip());
  }

  private void saveDemographics(Connection connection, int employeeId, EmployeeRow employee)
      throws SQLException {

    execute(
        connection,
        """
        INSERT INTO demographics (
            empID,
            DOB,
            mobile_phone,
            emergency_contact_name,
            emergency_contact_mobile
        )
        VALUES (?, ?, ?, ?, ?) AS incoming

        ON DUPLICATE KEY UPDATE
            DOB = incoming.DOB,
            mobile_phone = incoming.mobile_phone,
            emergency_contact_name =
                incoming.emergency_contact_name,
            emergency_contact_mobile =
                incoming.emergency_contact_mobile
        """,
        employeeId,
        employee.dateOfBirth(),
        employee.phone().strip(),
        employee.emergencyContactName().strip(),
        employee.emergencyContactPhone().strip());
  }

  private void saveAssignments(
      Connection connection, int employeeId, int divisionId, int jobTitleId) throws SQLException {

    execute(connection, "DELETE FROM employee_division WHERE empid = ?", employeeId);

    execute(connection, "DELETE FROM employee_job_titles WHERE empID = ?", employeeId);

    execute(
        connection,
        """
        INSERT INTO employee_division (empid, divID)
        VALUES (?, ?)
        """,
        employeeId,
        divisionId);

    execute(
        connection,
        """
        INSERT INTO employee_job_titles (empID, job_titleID)
        VALUES (?, ?)
        """,
        employeeId,
        jobTitleId);
  }

  private int resolveDivision(Connection connection, String division) throws SQLException {

    return lookupId(
            connection,
            """
            SELECT divID
            FROM division
            WHERE Name = ?
            FOR UPDATE
            """,
            division.strip(),
            "Division")
        .orElseThrow(() -> new IllegalArgumentException("Select an existing division."));
  }

  private int resolveJobTitle(Connection connection, String jobTitle) throws SQLException {

    return lookupId(
            connection,
            """
            SELECT job_titleID
            FROM job_titles
            WHERE job_title = ?
            FOR UPDATE
            """,
            jobTitle.strip(),
            "Job title")
        .orElseThrow(() -> new IllegalArgumentException("Select an existing job title."));
  }

  private int resolveCity(Connection connection, String city) throws SQLException {

    String name = city.strip();

    var existing =
        lookupId(
            connection,
            """
            SELECT cityID
            FROM cities
            WHERE cityName = ?
            FOR UPDATE
            """,
            name,
            "City");

    if (existing.isPresent()) {
      return existing.get();
    }

    return insertGenerated(connection, "INSERT INTO cities (cityName) VALUES (?)", name);
  }

  private int resolveState(Connection connection, String state) throws SQLException {

    String abbreviation = state.strip().toUpperCase(Locale.ROOT);

    var existing =
        lookupId(
            connection,
            """
            SELECT stateID
            FROM states
            WHERE abbreviation = ?
            FOR UPDATE
            """,
            abbreviation,
            "State");

    if (existing.isPresent()) {
      return existing.get();
    }

    return insertGenerated(
        connection, "INSERT INTO states (abbreviation) VALUES (?)", abbreviation);
  }

  private void ensureUniqueIdentifiers(
      Connection connection, EmployeeRow employee, Integer excludedId) throws SQLException {

    int id = excludedId == null ? 0 : excludedId;

    if (exists(
        connection,
        """
        SELECT empID
        FROM employees
        WHERE empID <> ?
          AND REPLACE(TRIM(SSN), '-', '') = ?
        LIMIT 1
        FOR UPDATE
        """,
        id,
        EmployeeValidator.normalizeSsn(employee.ssn()))) {

      throw new IllegalArgumentException("An employee with this SSN already exists.");
    }

    if (exists(
        connection,
        """
        SELECT empID
        FROM employees
        WHERE empID <> ?
          AND LOWER(TRIM(email)) = LOWER(?)
        LIMIT 1
        FOR UPDATE
        """,
        id,
        employee.email().strip())) {

      throw new IllegalArgumentException("An employee with this email already exists.");
    }
  }

  private void requireEmployee(Connection connection, int employeeId) throws SQLException {

    if (!exists(
        connection,
        """
        SELECT empID
        FROM employees
        WHERE empID = ?
        FOR UPDATE
        """,
        employeeId)) {

      throw new IllegalArgumentException("Employee not found.");
    }
  }

  private List<EmployeeRow> queryEmployees(Connection connection, String sql, Object... parameters)
      throws SQLException {

    var employees = new ArrayList<EmployeeRow>();

    try (var statement = connection.prepareStatement(sql)) {

      bind(statement, parameters);

      try (var result = statement.executeQuery()) {

        while (result.next()) {
          employees.add(mapEmployee(result));
        }
      }
    }

    return List.copyOf(employees);
  }

  private List<String> queryNames(String sql) throws SQLException {

    var names = new ArrayList<String>();

    try (var connection = database.openConnection();
        var statement = connection.prepareStatement(sql);
        var result = statement.executeQuery()) {

      while (result.next()) {
        names.add(result.getString(1));
      }
    }

    return List.copyOf(names);
  }

  private EmployeeRow mapEmployee(ResultSet result) throws SQLException {

    validateAssignments(result);

    return new EmployeeRow(
        result.getInt("empID"),
        result.getString("Fname"),
        result.getString("Lname"),
        result.getObject("DOB", LocalDate.class),
        result.getString("SSN"),
        result.getString("email"),
        result.getObject("HireDate", LocalDate.class),
        result.getString("division_name"),
        result.getString("job_title"),
        result.getBigDecimal("Salary"),
        result.getString("mobile_phone"),
        result.getString("street"),
        result.getString("cityName"),
        result.getString("abbreviation"),
        result.getString("zip"),
        result.getString("emergency_contact_name"),
        result.getString("emergency_contact_mobile"));
  }

  private static void validateAssignments(ResultSet result) throws SQLException {

    if (result.getInt("division_count") > 1 || result.getInt("job_title_count") > 1) {

      throw new SQLException(
          "Employee "
              + result.getInt("empID")
              + " has multiple employment assignments. "
              + "One reporting division and job title "
              + "are required.");
    }
  }

  private static Optional<Integer> lookupId(
      Connection connection, String sql, String value, String label) throws SQLException {

    try (var statement = connection.prepareStatement(sql)) {

      statement.setString(1, value);

      try (var result = statement.executeQuery()) {

        if (!result.next()) {
          return Optional.empty();
        }

        int id = result.getInt(1);

        if (result.next()) {

          throw new IllegalArgumentException("Multiple matching " + label + " entries exist.");
        }

        return Optional.of(id);
      }
    }
  }

  private static boolean exists(Connection connection, String sql, Object... parameters)
      throws SQLException {

    try (var statement = connection.prepareStatement(sql)) {

      bind(statement, parameters);

      try (var result = statement.executeQuery()) {
        return result.next();
      }
    }
  }

  private static int execute(Connection connection, String sql, Object... parameters)
      throws SQLException {

    try (var statement = connection.prepareStatement(sql)) {

      bind(statement, parameters);

      return statement.executeUpdate();
    }
  }

  private static int insertGenerated(Connection connection, String sql, Object... parameters)
      throws SQLException {

    try (var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

      bind(statement, parameters);

      if (statement.executeUpdate() != 1) {

        throw new SQLException("Record creation did not complete.");
      }

      try (var keys = statement.getGeneratedKeys()) {

        if (!keys.next()) {
          throw new SQLException("No generated identifier was returned.");
        }

        int id = keys.getInt(1);

        if (id <= 0) {
          throw new SQLException("Invalid generated identifier.");
        }

        return id;
      }
    }
  }

  private static void bind(java.sql.PreparedStatement statement, Object... parameters)
      throws SQLException {

    for (int i = 0; i < parameters.length; i++) {

      statement.setObject(i + 1, parameters[i]);
    }
  }

  private static String formatSsn(String ssn) {

    var digits = EmployeeValidator.normalizeSsn(ssn);

    return digits.substring(0, 3) + "-" + digits.substring(3, 5) + "-" + digits.substring(5);
  }

  private static String text(String value) {
    return value == null ? "" : value;
  }

  private <T> T inTransaction(TransactionOperation<T> operation) throws SQLException {

    try (var connection = database.openConnection()) {

      connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

      connection.setAutoCommit(false);

      try {

        T result = operation.execute(connection);

        connection.commit();

        return result;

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

  @FunctionalInterface
  private interface TransactionOperation<T> {

    T execute(Connection connection) throws SQLException;
  }
}
