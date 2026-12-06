package com.companyz.ems.service;

import com.companyz.ems.database.Database;
import com.companyz.ems.repository.EmployeeRepository;
import com.companyz.ems.repository.PayrollRepository;
import com.companyz.ems.repository.SalaryRepository;
import com.companyz.ems.repository.UserRepository;
import com.companyz.ems.security.AuthenticationService;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

public final class DatabaseApplicationServices implements ApplicationServices {

  private final AuthenticationService authentication;

  private final EmployeeRepository employees;

  private final PayrollRepository payroll;

  private final SalaryRepository salaries;

  public DatabaseApplicationServices(Database database) {

    Objects.requireNonNull(database);

    authentication = new AuthenticationService(new UserRepository(database));

    employees = new EmployeeRepository(database);

    payroll = new PayrollRepository(database);

    salaries = new SalaryRepository(database);
  }

  @Override
  public Optional<WorkspaceService> signIn(String username, String password) {

    Objects.requireNonNull(username);
    Objects.requireNonNull(password);

    if (username.isBlank() || password.isEmpty()) {

      return Optional.empty();
    }

    char[] passwordCharacters = password.toCharArray();

    try {

      return authentication
          .authenticate(username, passwordCharacters)
          .<WorkspaceService>map(
              session -> new DatabaseWorkspaceService(session, employees, payroll, salaries));

    } catch (SQLException exception) {

      throw DatabaseAccessException.from("Authentication", exception);

    } finally {

      Arrays.fill(passwordCharacters, '\0');
    }
  }
}
