package com.companyz.ems.service;

import com.companyz.ems.security.UserSession;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.model.NewHireRow;
import com.companyz.ems.ui.model.PayrollRow;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface WorkspaceService {

  UserSession session();

  List<EmployeeRow> employees();

  List<PayrollRow> payroll();

  Optional<EmployeeRow> ownEmployee();

  List<NewHireRow> newHires();

  List<String> divisions();

  List<String> jobTitles();

  int nextEmployeeId();

  void addEmployee(EmployeeRow employee);

  void updateEmployee(EmployeeRow employee);

  void deleteEmployee(EmployeeRow employee);

  void applySalaryIncreases(
      List<EmployeeRow> expectedEmployees, Map<Integer, BigDecimal> newSalaries);

  void createEmployeeAccount(int employeeId, String username, char[] password);

  void signOut();
}
