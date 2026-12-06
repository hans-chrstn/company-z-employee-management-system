package com.companyz.ems.ui.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeRow(
    int id,
    String firstName,
    String lastName,
    LocalDate dateOfBirth,
    String ssn,
    String email,
    LocalDate hireDate,
    String division,
    String jobTitle,
    BigDecimal salary,
    String phone,
    String street,
    String city,
    String state,
    String zip,
    String emergencyContactName,
    String emergencyContactPhone) {
  public String name() {
    return firstName + " " + lastName;
  }

  public String maskedSsn() {
    return "***-**-" + ssn.substring(ssn.length() - 4);
  }

  public EmployeeRow withSalary(BigDecimal newSalary) {
    return new EmployeeRow(
        id,
        firstName,
        lastName,
        dateOfBirth,
        ssn,
        email,
        hireDate,
        division,
        jobTitle,
        newSalary,
        phone,
        street,
        city,
        state,
        zip,
        emergencyContactName,
        emergencyContactPhone);
  }
}
