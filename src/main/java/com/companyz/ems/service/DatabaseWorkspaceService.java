package com.companyz.ems.service;

import com.companyz.ems.repository.EmployeeRepository;
import com.companyz.ems.repository.PayrollRepository;
import com.companyz.ems.repository.SalaryRepository;
import com.companyz.ems.security.AuthenticationService;
import com.companyz.ems.security.Role;
import com.companyz.ems.security.UserSession;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.model.NewHireRow;
import com.companyz.ems.ui.model.PayrollRow;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

public final class DatabaseWorkspaceService implements WorkspaceService {

  private final UserSession session;

  private final EmployeeRepository employees;

  private final PayrollRepository payroll;

  private final SalaryRepository salaries;

  private final AuthenticationService authentication;

  private final AtomicBoolean active = new AtomicBoolean(true);

  DatabaseWorkspaceService(
      UserSession session,
      EmployeeRepository employees,
      PayrollRepository payroll,
      SalaryRepository salaries,
      AuthenticationService authentication) {

    this.session = Objects.requireNonNull(session);
    this.employees = Objects.requireNonNull(employees);
    this.payroll = Objects.requireNonNull(payroll);
    this.salaries = Objects.requireNonNull(salaries);
    this.authentication = Objects.requireNonNull(authentication);
  }

  @Override
  public UserSession session() {

    requireActive();

    return session;
  }

  @Override
  public List<EmployeeRow> employees() {

    requireActive();

    if (!session.isAdmin()) {

      return List.of();
    }

    return execute("Employee retrieval", employees::findAll);
  }

  @Override
  public List<PayrollRow> payroll() {

    requireActive();

    if (session.isAdmin()) {

      return execute("Payroll retrieval", payroll::findAll);
    }

    int employeeId = requireEmployeeId();

    return execute("Pay history retrieval", () -> payroll.findByEmployeeId(employeeId));
  }

  @Override
  public Optional<EmployeeRow> ownEmployee() {

    requireActive();

    if (session.isAdmin()) {

      return Optional.empty();
    }

    int employeeId = requireEmployeeId();

    return execute("Personal information retrieval", () -> employees.findById(employeeId));
  }

  @Override
  public List<NewHireRow> newHires() {

    requireActive();

    return execute("New hire retrieval", employees::findNewHires);
  }

  @Override
  public List<String> divisions() {

    requireAdmin();

    return execute("Division retrieval", employees::findDivisions);
  }

  @Override
  public List<String> jobTitles() {

    requireAdmin();

    return execute("Job title retrieval", employees::findJobTitles);
  }

  @Override
  public int nextEmployeeId() {

    requireAdmin();

    return 0;
  }

  @Override
  public void addEmployee(EmployeeRow employee) {

    requireAdmin();

    Objects.requireNonNull(employee);

    if (employee.id() != 0) {

      throw new IllegalArgumentException("New employee IDs are assigned by the database.");
    }

    execute("Employee creation", () -> employees.insert(employee));
  }

  @Override
  public void updateEmployee(EmployeeRow employee) {

    requireAdmin();

    Objects.requireNonNull(employee);

    execute(
        "Employee update",
        () -> {
          employees.update(employee);

          return null;
        });
  }

  @Override
  public void deleteEmployee(EmployeeRow employee) {

    requireAdmin();

    Objects.requireNonNull(employee);

    execute(
        "Employee deletion",
        () -> {
          employees.delete(employee.id());

          return null;
        });
  }

  @Override
  public void applySalaryIncreases(
      List<EmployeeRow> expectedEmployees, Map<Integer, BigDecimal> newSalaries) {

    requireAdmin();

    execute(
        "Salary adjustment",
        () -> {
          salaries.applySalaryIncreases(expectedEmployees, newSalaries);

          return null;
        });
  }

  @Override
  public void createEmployeeAccount(int employeeId, String username, char[] password) {

    requireAdmin();

    if (employeeId <= 0) {

      throw new IllegalArgumentException("Select a valid employee.");
    }

    execute(
        "Employee account creation",
        () -> {
          if (employees.findById(employeeId).isEmpty()) {

            throw new IllegalArgumentException("Employee no longer exists.");
          }

          authentication.createAccount(username, password, Role.EMPLOYEE, employeeId);

          return null;
        });
  }

  @Override
  public void signOut() {

    active.set(false);
  }

  private void requireActive() {

    if (!active.get()) {

      throw new IllegalArgumentException("Your session has ended. Sign in again.");
    }
  }

  private void requireAdmin() {

    requireActive();

    if (!session.isAdmin()) {

      throw new IllegalArgumentException("HR administrator privileges are required.");
    }
  }

  private int requireEmployeeId() {

    requireActive();

    if (session.isAdmin() || session.employeeId() == null || session.employeeId() <= 0) {

      throw new IllegalArgumentException("An employee session is required.");
    }

    return session.employeeId();
  }

  private <T> T execute(String operation, DatabaseOperation<T> action) {

    requireActive();

    try {

      return action.execute();

    } catch (SQLException exception) {

      throw DatabaseAccessException.from(operation, exception);
    }
  }

  @FunctionalInterface
  private interface DatabaseOperation<T> {

    T execute() throws SQLException;
  }
}
