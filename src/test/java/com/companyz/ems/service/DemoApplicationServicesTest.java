package com.companyz.ems.service;

import static org.junit.jupiter.api.Assertions.*;

import com.companyz.ems.ui.model.EmployeeRow;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

final class DemoApplicationServicesTest {

  private static final String PASSWORD = "demo";

  private static final String NEW_ACCOUNT_PASSWORD = "CompanyZ-Demo-2026!";

  private DemoApplicationServices application;

  @BeforeEach
  void initialize() {

    application = new DemoApplicationServices();
  }

  @Test
  void authenticatesDemoAccounts() {

    assertTrue(application.signIn("demo-hr", PASSWORD).orElseThrow().session().isAdmin());

    assertFalse(application.signIn("demo-employee", PASSWORD).orElseThrow().session().isAdmin());

    assertTrue(application.signIn("demo-hr", "incorrect").isEmpty());
  }

  @Test
  void restrictsEmployeeAccess() {

    var employee = application.signIn("demo-employee", PASSWORD).orElseThrow();

    assertTrue(employee.employees().isEmpty());

    assertEquals(1, employee.ownEmployee().orElseThrow().id());

    assertFalse(employee.payroll().isEmpty());

    assertTrue(employee.payroll().stream().allMatch(row -> row.employeeId() == 1));

    assertThrows(IllegalArgumentException.class, () -> employee.addEmployee(fixture()));

    assertThrows(IllegalArgumentException.class, employee::divisions);

    employee.signOut();

    assertThrows(IllegalArgumentException.class, employee::session);
  }

  @Test
  void supportsEmployeeCreationUpdateAndDeletion() {

    var admin = admin();

    admin.addEmployee(fixture());

    var employee =
        admin.employees().stream()
            .filter(row -> row.email().equals("test@example.com"))
            .findFirst()
            .orElseThrow();

    assertTrue(employee.id() > 0);

    assertThrows(IllegalArgumentException.class, () -> admin.addEmployee(fixture()));

    admin.updateEmployee(employee.withSalary(new BigDecimal("55000.00")));

    assertEquals(
        new BigDecimal("55000.00"),
        admin.employees().stream()
            .filter(row -> row.id() == employee.id())
            .findFirst()
            .orElseThrow()
            .salary());

    admin.deleteEmployee(employee);

    assertTrue(admin.employees().stream().noneMatch(row -> row.id() == employee.id()));
  }

  @Test
  void protectsPayrollHistory() {

    var admin = admin();

    var employee =
        admin.employees().stream().filter(row -> row.id() == 1).findFirst().orElseThrow();

    assertThrows(IllegalArgumentException.class, () -> admin.deleteEmployee(employee));
  }

  @Test
  void validatesAllSalaryChangesBeforeApplying() {

    var admin = admin();

    var before = admin.employees();

    assertThrows(
        IllegalArgumentException.class,
        () ->
            admin.applySalaryIncreases(
                before,
                Map.of(
                    1, new BigDecimal("55000.00"),
                    2, new BigDecimal("-100.00"))));

    assertEquals(before, admin.employees());

    admin.applySalaryIncreases(before, Map.of(1, new BigDecimal("55000.00")));

    assertEquals(
        new BigDecimal("55000.00"),
        admin.employees().stream().filter(row -> row.id() == 1).findFirst().orElseThrow().salary());
  }

  @Test
  void createsEmployeeAccounts() {

    var admin = admin();

    admin.createEmployeeAccount(2, "new-employee", NEW_ACCOUNT_PASSWORD.toCharArray());

    var employee = application.signIn("new-employee", NEW_ACCOUNT_PASSWORD).orElseThrow();

    assertEquals(2, employee.ownEmployee().orElseThrow().id());

    assertThrows(
        IllegalArgumentException.class,
        () ->
            admin.createEmployeeAccount(
                2, "duplicate-account", NEW_ACCOUNT_PASSWORD.toCharArray()));
  }

  private WorkspaceService admin() {

    return application.signIn("demo-hr", PASSWORD).orElseThrow();
  }

  private static EmployeeRow fixture() {

    return new EmployeeRow(
        0,
        "Test",
        "Employee",
        LocalDate.of(2000, 1, 1),
        "999-99-9990",
        "test@example.com",
        LocalDate.now(),
        "Systems",
        "Software engineer",
        new BigDecimal("50000.00"),
        "404-555-0199",
        "200 Example Street",
        "Atlanta",
        "GA",
        "30303",
        "Test Contact",
        "404-555-0188");
  }
}
