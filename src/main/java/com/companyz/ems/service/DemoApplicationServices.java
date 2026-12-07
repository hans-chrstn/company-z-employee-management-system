package com.companyz.ems.service;

import com.companyz.ems.security.AuthenticationService;
import com.companyz.ems.security.PasswordHasher;
import com.companyz.ems.security.Role;
import com.companyz.ems.security.UserSession;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.model.NewHireRow;
import com.companyz.ems.ui.model.PayrollRow;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

public final class DemoApplicationServices implements ApplicationServices {

  private record Account(UserSession session, String passwordHash) {}

  private static final List<String> DIVISIONS = List.of("HR", "Marketing", "Systems");

  private static final List<String> JOB_TITLES =
      List.of("HR specialist", "Marketing associate", "Software engineer");

  private final Map<Integer, EmployeeRow> employees = new LinkedHashMap<>();

  private final Map<String, Account> accounts = new LinkedHashMap<>();

  private final List<PayrollRow> payroll = new ArrayList<>();

  private int nextId = 4;

  public DemoApplicationServices() {

    var today = LocalDate.now();

    employees.put(
        1,
        sampleEmployee(
            1, "Alex", "Morgan", "Systems", "Software engineer", "50000.00", today.minusYears(2)));

    employees.put(
        2,
        sampleEmployee(
            2, "Jordan", "Taylor", "HR", "HR specialist", "65000.00", today.minusMonths(6)));

    employees.put(
        3,
        sampleEmployee(
            3,
            "Casey",
            "Rivera",
            "Marketing",
            "Marketing associate",
            "45000.00",
            today.minusDays(7)));

    var password = "demo".toCharArray();

    try {

      var hash = PasswordHasher.hash(password);

      accounts.put("demo-hr", new Account(new UserSession("demo-hr", Role.HR_ADMIN, null), hash));

      accounts.put(
          "demo-employee", new Account(new UserSession("demo-employee", Role.EMPLOYEE, 1), hash));

    } finally {

      Arrays.fill(password, '\0');
    }

    int payId = 1;

    for (var date :
        List.of(
            today.withDayOfMonth(1),
            today.minusMonths(1).withDayOfMonth(1),
            today.minusMonths(2).withDayOfMonth(1))) {

      for (var employee : employees.values()) {

        if (date.isBefore(employee.hireDate())) {
          continue;
        }

        payroll.add(
            new PayrollRow(
                payId++,
                employee.id(),
                date,
                new BigDecimal("2000.00"),
                new BigDecimal("200.00"),
                new BigDecimal("29.00"),
                new BigDecimal("124.00"),
                new BigDecimal("80.00"),
                new BigDecimal("100.00"),
                new BigDecimal("50.00"),
                employee.jobTitle(),
                employee.division()));
      }
    }
  }

  @Override
  public synchronized Optional<WorkspaceService> signIn(String username, String password) {

    Objects.requireNonNull(username);
    Objects.requireNonNull(password);

    var account = accounts.get(username.strip().toLowerCase(Locale.ROOT));

    if (account == null || password.isEmpty()) {

      return Optional.empty();
    }

    var secret = password.toCharArray();

    try {

      if (!PasswordHasher.verify(secret, account.passwordHash())) {

        return Optional.empty();
      }

      return Optional.of(new DemoWorkspace(account.session()));

    } finally {

      Arrays.fill(secret, '\0');
    }
  }

  private static EmployeeRow sampleEmployee(
      int id,
      String firstName,
      String lastName,
      String division,
      String jobTitle,
      String salary,
      LocalDate hireDate) {

    return new EmployeeRow(
        id,
        firstName,
        lastName,
        LocalDate.of(1995 + id, 5, 15),
        "999-99-" + (9100 + id),
        firstName.toLowerCase(Locale.ROOT)
            + "."
            + lastName.toLowerCase(Locale.ROOT)
            + "@example.com",
        hireDate,
        division,
        jobTitle,
        new BigDecimal(salary),
        "404-555-010" + id,
        "100 Example Street",
        "Atlanta",
        "GA",
        "30303",
        "Demo Contact",
        "404-555-0190");
  }

  private static EmployeeRow withId(EmployeeRow employee, int id) {

    return new EmployeeRow(
        id,
        employee.firstName(),
        employee.lastName(),
        employee.dateOfBirth(),
        employee.ssn(),
        employee.email(),
        employee.hireDate(),
        employee.division(),
        employee.jobTitle(),
        employee.salary(),
        employee.phone(),
        employee.street(),
        employee.city(),
        employee.state(),
        employee.zip(),
        employee.emergencyContactName(),
        employee.emergencyContactPhone());
  }

  private EmployeeRow requireEmployee(int id) {

    var employee = employees.get(id);

    if (employee == null) {

      throw new IllegalArgumentException("Employee not found.");
    }

    return employee;
  }

  private void validateEmployee(EmployeeRow employee) {

    EmployeeValidator.validate(employee);

    if (!DIVISIONS.contains(employee.division()) || !JOB_TITLES.contains(employee.jobTitle())) {

      throw new IllegalArgumentException("Select a valid division and job title.");
    }

    var ssn = EmployeeValidator.normalizeSsn(employee.ssn());

    for (var existing : employees.values()) {

      if (existing.id() == employee.id()) {
        continue;
      }

      if (EmployeeValidator.normalizeSsn(existing.ssn()).equals(ssn)) {

        throw new IllegalArgumentException("An employee with this SSN already exists.");
      }

      if (existing.email().strip().equalsIgnoreCase(employee.email().strip())) {

        throw new IllegalArgumentException("An employee with this email already exists.");
      }
    }
  }

  private PayrollRow currentAssignment(PayrollRow row) {

    var employee = requireEmployee(row.employeeId());

    return new PayrollRow(
        row.payId(),
        row.employeeId(),
        row.payDate(),
        row.earnings(),
        row.federalTax(),
        row.medicare(),
        row.socialSecurity(),
        row.stateTax(),
        row.retirement(),
        row.healthCare(),
        employee.jobTitle(),
        employee.division());
  }

  private final class DemoWorkspace implements WorkspaceService {

    private final UserSession session;

    private boolean active = true;

    private DemoWorkspace(UserSession session) {

      this.session = session;
    }

    private void requireActive() {

      if (!active) {

        throw new IllegalArgumentException("Your session has ended. Sign in again.");
      }
    }

    private void requireAdmin() {

      requireActive();

      if (!session.isAdmin()) {

        throw new IllegalArgumentException("HR administrator privileges are required.");
      }
    }

    private <T> T read(Supplier<T> operation) {

      synchronized (DemoApplicationServices.this) {
        requireActive();

        return operation.get();
      }
    }

    private void write(Runnable operation) {

      synchronized (DemoApplicationServices.this) {
        requireAdmin();

        operation.run();
      }
    }

    @Override
    public UserSession session() {

      return read(() -> session);
    }

    @Override
    public List<EmployeeRow> employees() {

      return read(() -> session.isAdmin() ? List.copyOf(employees.values()) : List.of());
    }

    @Override
    public List<PayrollRow> payroll() {

      return read(() ->
          payroll.stream()
              .filter(row ->
                  session.isAdmin() || Objects.equals(row.employeeId(), session.employeeId()))
              .map(DemoApplicationServices.this::currentAssignment)
              .sorted(
                  Comparator.comparing(PayrollRow::payDate)
                      .reversed()
                      .thenComparing(Comparator.comparingInt(PayrollRow::payId).reversed()))
              .toList());
    }

    @Override
    public Optional<EmployeeRow> ownEmployee() {

      return read(() ->
          session.isAdmin()
              ? Optional.empty()
              : Optional.ofNullable(employees.get(session.employeeId())));
    }

    @Override
    public List<NewHireRow> newHires() {

      return read(() ->
          employees.values().stream()
              .map(NewHireRow::fromEmployee)
              .sorted(Comparator.comparing(NewHireRow::hireDate).reversed())
              .toList());
    }

    @Override
    public List<String> divisions() {

      return read(() -> {
        requireAdmin();

        return DIVISIONS;
      });
    }

    @Override
    public List<String> jobTitles() {

      return read(() -> {
        requireAdmin();

        return JOB_TITLES;
      });
    }

    @Override
    public int nextEmployeeId() {

      return read(() -> {
        requireAdmin();

        return 0;
      });
    }

    @Override
    public void addEmployee(EmployeeRow employee) {

      write(() -> {
        if (employee.id() != 0) {

          throw new IllegalArgumentException("New employee IDs are assigned automatically.");
        }

        validateEmployee(employee);

        int id = nextId++;

        employees.put(id, withId(employee, id));
      });
    }

    @Override
    public void updateEmployee(EmployeeRow employee) {

      write(() -> {
        requireEmployee(employee.id());

        validateEmployee(employee);

        employees.put(employee.id(), employee);
      });
    }

    @Override
    public void deleteEmployee(EmployeeRow employee) {

      write(() -> {
        requireEmployee(employee.id());

        if (payroll.stream().anyMatch(row -> row.employeeId() == employee.id())) {

          throw new IllegalArgumentException("Employees with payroll history cannot be deleted.");
        }

        accounts
            .entrySet()
            .removeIf(
                entry -> Objects.equals(entry.getValue().session().employeeId(), employee.id()));

        employees.remove(employee.id());
      });
    }

    @Override
    public void applySalaryIncreases(
        List<EmployeeRow> expectedEmployees, Map<Integer, BigDecimal> newSalaries) {

      write(() -> {
        var expected = new LinkedHashMap<Integer, BigDecimal>();

        for (var employee : expectedEmployees) {

          expected.put(employee.id(), employee.salary());
        }

        var current = new LinkedHashMap<Integer, BigDecimal>();

        for (var employee : employees.values()) {

          current.put(employee.id(), employee.salary());
        }

        if (!expected.equals(current)) {

          throw new IllegalArgumentException("Employee salaries have changed. Preview again.");
        }

        var replacements = new LinkedHashMap<Integer, EmployeeRow>();

        for (var entry : newSalaries.entrySet()) {

          var employee = requireEmployee(entry.getKey());

          var salary = entry.getValue();

          EmployeeValidator.validateSalary(salary);

          if (salary.compareTo(employee.salary()) <= 0) {

            throw new IllegalArgumentException(
                "The new salary must be greater than the current salary.");
          }

          replacements.put(employee.id(), employee.withSalary(salary));
        }

        employees.putAll(replacements);
      });
    }

    @Override
    public void createEmployeeAccount(int employeeId, String username, char[] password) {

      write(() -> {
        requireEmployee(employeeId);

        var newSession =
            AuthenticationService.validateNewAccount(username, password, Role.EMPLOYEE, employeeId);

        if (accounts.containsKey(newSession.username())) {

          throw new IllegalArgumentException("This username already exists.");
        }

        if (accounts.values().stream()
            .anyMatch(account -> Objects.equals(account.session().employeeId(), employeeId))) {

          throw new IllegalArgumentException("This employee already has an account.");
        }

        accounts.put(newSession.username(), new Account(newSession, PasswordHasher.hash(password)));
      });
    }

    @Override
    public void signOut() {

      synchronized (DemoApplicationServices.this) {
        active = false;
      }
    }
  }
}
