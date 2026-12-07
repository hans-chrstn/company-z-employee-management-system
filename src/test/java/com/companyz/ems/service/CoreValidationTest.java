package com.companyz.ems.service;

import static org.junit.jupiter.api.Assertions.*;

import com.companyz.ems.database.DatabaseConfiguration;
import com.companyz.ems.security.AuthenticationService;
import com.companyz.ems.security.Role;
import com.companyz.ems.security.UserSession;
import com.companyz.ems.ui.navigation.Route;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

final class CoreValidationTest {

  @Test
  void acceptsValidSalaryBoundaries() {

    assertDoesNotThrow(() -> EmployeeValidator.validateSalary(new BigDecimal("0.01")));

    assertDoesNotThrow(() -> EmployeeValidator.validateSalary(new BigDecimal("99999999.99")));
  }

  @Test
  void rejectsInvalidSalaries() {

    for (var value : new String[] {"0", "-100", "100.001", "100000000.00"}) {

      assertThrows(
          IllegalArgumentException.class,
          () -> EmployeeValidator.validateSalary(new BigDecimal(value)));
    }
  }

  @Test
  void normalizesValidSsn() {

    assertEquals("999999001", EmployeeValidator.normalizeSsn("999-99-9001"));

    assertEquals("999999001", EmployeeValidator.normalizeSsn("999999001"));
  }

  @Test
  void rejectsInvalidSsn() {

    assertThrows(IllegalArgumentException.class, () -> EmployeeValidator.normalizeSsn("1234"));

    assertThrows(IllegalArgumentException.class, () -> EmployeeValidator.normalizeSsn("invalid"));
  }

  @Test
  void normalizesAccountUsername() {

    var session =
        AuthenticationService.validateNewAccount(
            "  Test.Admin  ", "test-password-12345".toCharArray(), Role.HR_ADMIN, null);

    assertEquals("test.admin", session.username());
    assertTrue(session.isAdmin());
  }

  @Test
  void rejectsWeakPasswords() {

    assertThrows(
        IllegalArgumentException.class,
        () ->
            AuthenticationService.validateNewAccount(
                "admin", "short".toCharArray(), Role.HR_ADMIN, null));
  }

  @Test
  void rejectsInvalidUsername() {

    assertThrows(
        IllegalArgumentException.class,
        () ->
            AuthenticationService.validateNewAccount(
                "invalid username", "test-password-12345".toCharArray(), Role.HR_ADMIN, null));
  }

  @Test
  void employeeSessionRequiresEmployeeId() {

    assertThrows(
        IllegalArgumentException.class, () -> new UserSession("employee", Role.EMPLOYEE, null));

    assertThrows(
        IllegalArgumentException.class, () -> new UserSession("employee", Role.EMPLOYEE, 0));
  }

  @Test
  void administratorAccountCannotLinkEmployee() {

    assertThrows(
        IllegalArgumentException.class,
        () ->
            AuthenticationService.validateNewAccount(
                "admin", "test-password-12345".toCharArray(), Role.HR_ADMIN, 1));
  }

  @Test
  void employeeCannotAccessAdministrativeRoutes() {

    for (var route :
        new Route[] {Route.EMPLOYEES, Route.ADD_EMPLOYEE, Route.SALARY_MANAGEMENT, Route.REPORTS}) {

      assertFalse(route.isAccessibleBy(Role.EMPLOYEE));

      assertTrue(route.isAccessibleBy(Role.HR_ADMIN));
    }
  }

  @Test
  void bothRolesCanAccessNewHires() {

    assertTrue(Route.NEW_HIRES.isAccessibleBy(Role.EMPLOYEE));

    assertTrue(Route.NEW_HIRES.isAccessibleBy(Role.HR_ADMIN));
  }

  @Test
  void validDatabaseConfigurationCanBeCreated() {

    var configuration =
        DatabaseConfiguration.fromInput(
            "jdbc:mysql://localhost:3306/employeeData_setup_test", "test", "test-password", true);

    assertEquals("employeeData_setup_test", configuration.databaseName());

    assertTrue(configuration.autoSetupEnabled());
  }

  @Test
  void rejectsInvalidDatabaseConfiguration() {

    assertThrows(
        IllegalArgumentException.class,
        () ->
            DatabaseConfiguration.fromInput(
                "jdbc:postgresql://localhost/test", "test", "test-password", true));

    assertThrows(
        IllegalStateException.class,
        () ->
            DatabaseConfiguration.fromInput(
                DatabaseConfiguration.DEFAULT_URL, "", "test-password", true));
  }
}
