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

  public EmployeeRow {
    firstName = text(firstName);
    lastName = text(lastName);
    ssn = text(ssn);
    email = text(email);
    division = text(division);
    jobTitle = text(jobTitle);
    phone = text(phone);
    street = text(street);
    city = text(city);
    state = text(state);
    zip = text(zip);
    emergencyContactName = text(emergencyContactName);
    emergencyContactPhone = text(emergencyContactPhone);
  }

  public String name() {
    return (firstName + " " + lastName).strip();
  }

  public String maskedSsn() {
    var digits = ssn.replaceAll("\\D", "");

    if (digits.length() != 9) {
      return "Not available";
    }

    return "***-**-" + digits.substring(5);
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

  private static String text(String value) {
    return value == null ? "" : value;
  }
}
