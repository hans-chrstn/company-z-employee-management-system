package com.companyz.ems.database;

import static org.junit.jupiter.api.Assertions.*;

import com.companyz.ems.repository.EmployeeRepository;
import com.companyz.ems.repository.PayrollRepository;
import com.companyz.ems.repository.SalaryRepository;
import com.companyz.ems.service.DatabaseApplicationServices;
import com.companyz.ems.service.WorkspaceService;
import com.companyz.ems.ui.model.EmployeeRow;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

final class DatabaseWorkflowIT {

  private static final String TEST_URL = "jdbc:mysql://localhost:3306/employeeData_setup_test";

  private static final String ADMIN_PASSWORD = "integration-admin-password";

  private static final String EMPLOYEE_PASSWORD = "integration-employee-password";

  private Database server;

  private Database database;

  private DatabaseConfiguration configuration;

  @BeforeEach
  void initializeTestDatabase() throws SQLException {

    String url = required("COMPANYZ_TEST_DB_URL");

    if (!TEST_URL.equals(url)) {

      throw new IllegalStateException("Integration tests require exactly " + TEST_URL);
    }

    String user = required("COMPANYZ_TEST_DB_USER");

    String password = required("COMPANYZ_TEST_DB_PASSWORD");

    server = new Database("jdbc:mysql://localhost:3306/", user, password);

    configuration = DatabaseConfiguration.fromInput(url, user, password, true);

    dropTestDatabase();

    database = DatabaseStartup.open(configuration);
  }

  @AfterEach
  void cleanTestDatabase() throws SQLException {

    if (server != null) {

      dropTestDatabase();
    }
  }

  @Test
  void createsValidSchemaAutomatically() throws SQLException {

    try (var connection = database.openConnection()) {

      SchemaValidator.validate(connection);

      assertTrue(SchemaValidator.isAutoIncrement(connection, "employees", "empID"));

      assertEquals("employeeData_setup_test", connection.getCatalog());
    }

    assertEquals(0, count("employees"));

    assertEquals(0, count("user_accounts"));

    assertDoesNotThrow(() -> DatabaseStartup.open(configuration));
  }

  @Test
  void migratesSupportedLegacySchemaWithoutLosingEmployees() throws SQLException {

    bootstrap(true);

    var employees = new EmployeeRepository(database);

    var original = employees.findAll();

    execute("DROP TABLE user_accounts");

    try (var connection = database.openConnection();
        var statement = connection.createStatement()) {

      statement.execute("SET SESSION FOREIGN_KEY_CHECKS = 0");

      try {

        statement.executeUpdate(
            """
            ALTER TABLE employees
            MODIFY COLUMN empID INT NOT NULL
            """);

      } finally {

        statement.execute("SET SESSION FOREIGN_KEY_CHECKS = 1");
      }
    }

    database = DatabaseStartup.open(configuration);

    assertEquals(original, new EmployeeRepository(database).findAll());

    assertEquals(2, count("payroll"));

    assertEquals(0, count("user_accounts"));

    try (var connection = database.openConnection()) {

      assertTrue(SchemaValidator.isAutoIncrement(connection, "employees", "empID"));
    }
  }

  @Test
  void refusesIncompatibleSchema() throws SQLException {

    execute(
        """
        ALTER TABLE employees
        MODIFY COLUMN Fname VARCHAR(20) NOT NULL
        """);

    var error = assertThrows(SQLException.class, () -> DatabaseStartup.open(configuration));

    assertTrue(error.getMessage().contains("Incompatible schema"));
  }

  @Test
  void initializesAdministratorWithoutDemoEmployees() throws SQLException {

    var setup = new InitialSetupService(database);

    assertTrue(setup.inspect().administratorSetupRequired());

    assertTrue(setup.inspect().demoDataAvailable());

    bootstrap(false);

    assertFalse(setup.inspect().administratorSetupRequired());

    assertEquals(1, count("user_accounts"));

    assertEquals(0, count("employees"));

    assertEquals(0, count("payroll"));

    assertEquals(3, count("division"));

    assertEquals(3, count("job_titles"));
  }

  @Test
  void createsInitialAdministratorOnlyOnce() throws SQLException {

    bootstrap(true);

    var setup = new InitialSetupService(database);

    assertFalse(setup.inspect().administratorSetupRequired());

    assertThrows(
        IllegalArgumentException.class,
        () -> setup.createAdministrator("second-admin", ADMIN_PASSWORD.toCharArray(), false));

    assertEquals(1, count("user_accounts"));

    assertEquals(1, count("employees"));

    assertEquals(2, count("payroll"));
  }

  @Test
  void concurrentInitialSetupAllowsOnlyOneAdministrator() throws Exception {

    try (var executor = Executors.newFixedThreadPool(2)) {

      Callable<Boolean> first = () -> attemptBootstrap("first-admin");

      Callable<Boolean> second = () -> attemptBootstrap("second-admin");

      var results = executor.invokeAll(List.of(first, second));

      int successes = 0;

      for (var result : results) {

        if (result.get()) {

          successes++;
        }
      }

      assertEquals(1, successes);
    }

    assertEquals(1, count("user_accounts"));
  }

  @Test
  void authenticatesAndEnforcesRolePermissions() throws SQLException {

    bootstrap(true);

    var application = new DatabaseApplicationServices(database);

    assertTrue(application.signIn("admin", "incorrect").isEmpty());

    assertTrue(application.signIn("nonexistent", ADMIN_PASSWORD).isEmpty());

    var admin = application.signIn("admin", ADMIN_PASSWORD).orElseThrow();

    assertTrue(admin.session().isAdmin());

    int sampleId = admin.employees().getFirst().id();

    var employees = new EmployeeRepository(database);

    int otherId = employees.insert(fixture());

    try (var connection = database.openConnection();
        var statement =
            connection.prepareStatement(
                """
                INSERT INTO payroll (
                    pay_date, earnings, fed_tax, fed_med,
                    fed_SS, state_tax, retire_401k, health_care, empID
                )
                VALUES (
                    CURRENT_DATE, 1000.00, 100.00, 15.00,
                    62.00, 40.00, 50.00, 25.00, ?
                )
                """)) {

      statement.setInt(1, otherId);

      statement.executeUpdate();
    }

    admin.createEmployeeAccount(sampleId, "employee", EMPLOYEE_PASSWORD.toCharArray());

    assertThrows(
        IllegalArgumentException.class,
        () ->
            admin.createEmployeeAccount(
                sampleId, "duplicate-account", EMPLOYEE_PASSWORD.toCharArray()));

    var employee = application.signIn("employee", EMPLOYEE_PASSWORD).orElseThrow();

    assertFalse(employee.session().isAdmin());

    assertTrue(employee.employees().isEmpty());

    assertEquals(sampleId, employee.ownEmployee().orElseThrow().id());

    assertEquals(3, admin.payroll().size());

    assertEquals(2, employee.payroll().size());

    assertTrue(employee.payroll().stream().allMatch(row -> row.employeeId() == sampleId));

    assertEquals(2, employee.newHires().size());

    assertThrows(IllegalArgumentException.class, () -> employee.addEmployee(fixture()));

    assertThrows(
        IllegalArgumentException.class,
        () -> employee.updateEmployee(employee.ownEmployee().orElseThrow()));

    assertThrows(
        IllegalArgumentException.class,
        () -> employee.deleteEmployee(employee.ownEmployee().orElseThrow()));

    assertThrows(
        IllegalArgumentException.class, () -> employee.applySalaryIncreases(List.of(), Map.of()));

    assertThrows(
        IllegalArgumentException.class,
        () ->
            employee.createEmployeeAccount(
                otherId, "unauthorized", EMPLOYEE_PASSWORD.toCharArray()));

    employee.signOut();

    assertThrows(IllegalArgumentException.class, employee::payroll);

    execute(
        """
        UPDATE user_accounts
        SET enabled = FALSE
        WHERE username = 'employee'
        """);

    assertTrue(application.signIn("employee", EMPLOYEE_PASSWORD).isEmpty());

    admin.signOut();
  }

  @Test
  void createsUpdatesAndDeletesEmployeeRecords() throws SQLException {

    bootstrap(true);

    var employees = new EmployeeRepository(database);

    int id = employees.insert(fixture());

    assertTrue(id > 0);

    var employee = employees.findById(id).orElseThrow();

    assertEquals("Test Employee", employee.name());

    assertEquals("Systems", employee.division());

    assertEquals("Software engineer", employee.jobTitle());

    assertEquals("200 Test Street", employee.street());

    assertThrows(IllegalArgumentException.class, () -> employees.insert(fixture()));

    employees.update(employee.withSalary(new BigDecimal("52000.00")));

    assertEquals(new BigDecimal("52000.00"), employees.findById(id).orElseThrow().salary());

    var admin = administrator();

    admin.createEmployeeAccount(id, "temporary-employee", EMPLOYEE_PASSWORD.toCharArray());

    employees.delete(id);

    assertTrue(employees.findById(id).isEmpty());

    assertEquals(1, count("employees"));

    assertEquals(1, count("addresses"));

    assertEquals(1, count("demographics"));

    assertEquals(1, count("user_accounts"));

    int protectedEmployee = employees.findAll().getFirst().id();

    assertThrows(IllegalArgumentException.class, () -> employees.delete(protectedEmployee));

    assertEquals(2, count("payroll"));
  }

  @Test
  void rollsBackPartialEmployeeCreationAndUpdate() throws SQLException {

    bootstrap(true);

    var employees = new EmployeeRepository(database);

    execute(
        """
        ALTER TABLE demographics
        ADD CONSTRAINT chk_test_phone
        CHECK (mobile_phone <> '404-555-0199')
        """);

    assertThrows(SQLException.class, () -> employees.insert(fixture()));

    assertEquals(1, count("employees"));

    assertEquals(1, count("addresses"));

    assertEquals(1, count("demographics"));

    assertEquals(1, count("cities"));

    execute(
        """
        ALTER TABLE demographics
        DROP CHECK chk_test_phone
        """);

    int id = employees.insert(fixture());

    var employee = employees.findById(id).orElseThrow();

    execute(
        """
        ALTER TABLE demographics
        ADD CONSTRAINT chk_test_salary_update
        CHECK (mobile_phone <> '404-555-0188')
        """);

    var invalidUpdate =
        new EmployeeRow(
            employee.id(),
            employee.firstName(),
            employee.lastName(),
            employee.dateOfBirth(),
            employee.ssn(),
            employee.email(),
            employee.hireDate(),
            employee.division(),
            employee.jobTitle(),
            new BigDecimal("80000.00"),
            "404-555-0188",
            employee.street(),
            employee.city(),
            employee.state(),
            employee.zip(),
            employee.emergencyContactName(),
            employee.emergencyContactPhone());

    assertThrows(SQLException.class, () -> employees.update(invalidUpdate));

    assertEquals(employee, employees.findById(id).orElseThrow());
  }

  @Test
  void salaryAdjustmentsAreAtomic() throws SQLException {

    bootstrap(true);

    var employees = new EmployeeRepository(database);

    int secondId = employees.insert(fixture());

    var salaries = new SalaryRepository(database);

    var before = employees.findAll();

    int firstId = before.getFirst().id();

    salaries.applySalaryIncreases(
        before,
        Map.of(
            firstId, new BigDecimal("52500.00"),
            secondId, new BigDecimal("55000.00")));

    var after = employees.findAll();

    assertEquals(new BigDecimal("52500.00"), employees.findById(firstId).orElseThrow().salary());

    assertEquals(new BigDecimal("55000.00"), employees.findById(secondId).orElseThrow().salary());

    assertThrows(
        IllegalArgumentException.class,
        () -> salaries.applySalaryIncreases(before, Map.of(firstId, new BigDecimal("60000.00"))));

    assertThrows(
        IllegalArgumentException.class,
        () ->
            salaries.applySalaryIncreases(after, Map.of(firstId, new BigDecimal("100000000.00"))));

    execute(
        """
        ALTER TABLE employees
        ADD CONSTRAINT chk_test_salary
        CHECK (Salary <> 56000.00)
        """);

    assertThrows(
        SQLException.class,
        () ->
            salaries.applySalaryIncreases(
                after,
                Map.of(
                    firstId, new BigDecimal("60000.00"),
                    secondId, new BigDecimal("56000.00"))));

    assertEquals(after, employees.findAll());

    assertEquals(2, count("payroll"));
  }

  @Test
  void retrievesCorrectPayrollHistory() throws SQLException {

    bootstrap(true);

    var employee = new EmployeeRepository(database).findAll().getFirst();

    var payroll = new PayrollRepository(database);

    var rows = payroll.findByEmployeeId(employee.id());

    assertEquals(2, rows.size());

    assertFalse(rows.get(0).payDate().isBefore(rows.get(1).payDate()));

    assertEquals(new BigDecimal("2000.00"), rows.getFirst().earnings());

    assertEquals(new BigDecimal("583.00"), rows.getFirst().totalDeductions());

    assertEquals(new BigDecimal("1417.00"), rows.getFirst().netPay());

    assertEquals("Software engineer", rows.getFirst().jobTitle());

    assertEquals("Systems", rows.getFirst().division());

    assertEquals(
        new BigDecimal("4000.00"),
        payroll.findAll().stream()
            .map(row -> row.earnings())
            .reduce(BigDecimal.ZERO, BigDecimal::add));
  }

  private void bootstrap(boolean demo) throws SQLException {

    new InitialSetupService(database)
        .createAdministrator("admin", ADMIN_PASSWORD.toCharArray(), demo);
  }

  private boolean attemptBootstrap(String username) {

    try {

      new InitialSetupService(database)
          .createAdministrator(username, ADMIN_PASSWORD.toCharArray(), false);

      return true;

    } catch (SQLException | IllegalArgumentException expected) {

      return false;
    }
  }

  private WorkspaceService administrator() {

    return new DatabaseApplicationServices(database).signIn("admin", ADMIN_PASSWORD).orElseThrow();
  }

  private EmployeeRow fixture() {

    return new EmployeeRow(
        0,
        "Test",
        "Employee",
        LocalDate.of(1995, 1, 1),
        "999-99-9002",
        "test@example.invalid",
        LocalDate.now(),
        "Systems",
        "Software engineer",
        new BigDecimal("50000.00"),
        "404-555-0199",
        "200 Test Street",
        "Another Example City",
        "GA",
        "30301",
        "Test Contact",
        "404-555-0102");
  }

  private void execute(String sql) throws SQLException {

    try (var connection = database.openConnection();
        var statement = connection.createStatement()) {

      statement.executeUpdate(sql);
    }
  }

  private long count(String table) throws SQLException {

    try (var connection = database.openConnection();
        var statement = connection.createStatement();
        var result = statement.executeQuery("SELECT COUNT(*) FROM " + table)) {

      result.next();

      return result.getLong(1);
    }
  }

  private void dropTestDatabase() throws SQLException {

    try (var connection = server.openConnection();
        var statement = connection.createStatement()) {

      statement.executeUpdate("DROP DATABASE IF EXISTS employeeData_setup_test");
    }
  }

  private static String required(String name) {

    var value = System.getenv(name);

    if (value == null || value.isBlank()) {

      throw new IllegalStateException("Missing integration-test setting: " + name);
    }

    return value;
  }
}
