package com.companyz.ems.mock;

import com.companyz.ems.security.UserSession;
import com.companyz.ems.service.WorkspaceService;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.model.NewHireRow;
import com.companyz.ems.ui.model.PayrollRow;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

final class DemoWorkspaceService implements WorkspaceService {

  private final UserSession session;

  private final List<EmployeeRow> employees = new ArrayList<>(DemoEmployees.create());

  private final List<PayrollRow> payroll = DemoPayroll.create();

  private int nextEmployeeId;

  DemoWorkspaceService(UserSession session) {
    this.session = Objects.requireNonNull(session);

    nextEmployeeId = employees.stream().mapToInt(EmployeeRow::id).max().orElse(1000) + 1;
  }

  @Override
  public UserSession session() {
    return session;
  }

  @Override
  public List<EmployeeRow> employees() {
    if (!session.isAdmin()) {
      return List.of();
    }

    return List.copyOf(employees);
  }

  @Override
  public List<PayrollRow> payroll() {
    if (session.isAdmin()) {
      return List.copyOf(payroll);
    }

    return payroll.stream()
        .filter(statement -> statement.employeeId() == session.employeeId())
        .toList();
  }

  @Override
  public Optional<EmployeeRow> ownEmployee() {
    if (session.isAdmin()) {
      return Optional.empty();
    }

    return employees.stream().filter(employee -> employee.id() == session.employeeId()).findFirst();
  }

  @Override
  public List<NewHireRow> newHires() {
    return employees.stream().map(NewHireRow::fromEmployee).toList();
  }

  @Override
  public int nextEmployeeId() {
    requireAdmin();

    return nextEmployeeId;
  }

  @Override
  public void addEmployee(EmployeeRow employee) {
    requireAdmin();

    Objects.requireNonNull(employee);

    if (employee.id() != nextEmployeeId) {
      throw new IllegalArgumentException("Invalid employee ID.");
    }

    validateUniqueEmployee(employee);

    employees.add(employee);

    nextEmployeeId++;
  }

  @Override
  public void updateEmployee(EmployeeRow employee) {
    requireAdmin();

    Objects.requireNonNull(employee);

    int index = findEmployeeIndex(employee.id());

    validateUniqueEmployee(employee);

    employees.set(index, employee);
  }

  @Override
  public void deleteEmployee(EmployeeRow employee) {
    requireAdmin();

    Objects.requireNonNull(employee);

    if (!employees.remove(employee)) {
      throw new IllegalArgumentException("The employee record has changed or no longer exists.");
    }
  }

  @Override
  public void applySalaryIncreases(
      List<EmployeeRow> expectedEmployees, Map<Integer, BigDecimal> newSalaries) {

    requireAdmin();

    Objects.requireNonNull(expectedEmployees);
    Objects.requireNonNull(newSalaries);

    if (!employees.equals(expectedEmployees)) {
      throw new IllegalArgumentException("Employee records changed. Generate a new preview.");
    }

    if (newSalaries.isEmpty()) {
      return;
    }

    // Validate the entire adjustment before
    // modifying any employee records.
    for (var entry : newSalaries.entrySet()) {

      int index = findEmployeeIndex(entry.getKey());

      var current = employees.get(index);

      var newSalary = entry.getValue();

      if (newSalary == null
          || newSalary.compareTo(current.salary()) <= 0
          || newSalary.stripTrailingZeros().scale() > 2) {

        throw new IllegalArgumentException("Invalid salary increase for employee #" + current.id());
      }
    }

    var updated =
        employees.stream()
            .map(employee -> {
              var newSalary = newSalaries.get(employee.id());

              if (newSalary == null) {
                return employee;
              }

              return employee.withSalary(newSalary.setScale(2));
            })
            .toList();

    employees.clear();
    employees.addAll(updated);

    // Historical payroll records are not modified.
  }

  private int findEmployeeIndex(int employeeId) {
    for (int index = 0; index < employees.size(); index++) {

      if (employees.get(index).id() == employeeId) {
        return index;
      }
    }

    throw new IllegalArgumentException("Employee record was not found.");
  }

  private void validateUniqueEmployee(EmployeeRow employee) {

    for (var existing : employees) {

      if (existing.id() == employee.id()) {
        continue;
      }

      if (existing.ssn().equals(employee.ssn())) {
        throw new IllegalArgumentException("An employee with this SSN already exists.");
      }

      if (existing.email().equalsIgnoreCase(employee.email())) {

        throw new IllegalArgumentException("An employee with this email already exists.");
      }
    }
  }

  private void requireAdmin() {
    if (!session.isAdmin()) {
      throw new IllegalArgumentException("HR administrator privileges are required.");
    }
  }
}
