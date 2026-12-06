package com.companyz.ems.ui.model;

import java.time.LocalDate;

public record NewHireRow(
    int employeeId, String name, String division, String jobTitle, LocalDate hireDate) {
  public static NewHireRow fromEmployee(EmployeeRow employee) {
    return new NewHireRow(
        employee.id(),
        employee.name(),
        employee.division(),
        employee.jobTitle(),
        employee.hireDate());
  }
}
