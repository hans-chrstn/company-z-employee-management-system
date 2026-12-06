package com.companyz.ems.ui.mock;

import com.companyz.ems.ui.model.EmployeeRow;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class DemoEmployees {

  private DemoEmployees() {}

  public static List<EmployeeRow> create() {
    return List.of(
        employee(
            1001,
            "Alex",
            "Morgan",
            LocalDate.of(1995, 4, 12),
            LocalDate.of(2022, 8, 1),
            "Engineering",
            "Software Developer",
            "72000.00"),
        employee(
            1002,
            "Jamie",
            "Smith",
            LocalDate.of(1992, 8, 21),
            LocalDate.of(2023, 3, 15),
            "Finance",
            "Accountant",
            "58000.00"),
        employee(
            1003,
            "Taylor",
            "Lee",
            LocalDate.of(1988, 2, 15),
            LocalDate.of(2021, 6, 10),
            "Operations",
            "Manager",
            "85000.00"),
        employee(
            1004,
            "Jordan",
            "Davis",
            LocalDate.of(1998, 10, 3),
            LocalDate.of(2026, 11, 20),
            "Human Resources",
            "HR Specialist",
            "48000.00"),
        employee(
            1005,
            "Casey",
            "Wilson",
            LocalDate.of(1996, 6, 18),
            LocalDate.of(2026, 12, 1),
            "Marketing",
            "Marketing Analyst",
            "50000.00"));
  }

  private static EmployeeRow employee(
      int id,
      String firstName,
      String lastName,
      LocalDate dateOfBirth,
      LocalDate hireDate,
      String division,
      String jobTitle,
      String salary) {
    return new EmployeeRow(
        id,
        firstName,
        lastName,
        dateOfBirth,
        "000-00-" + id,
        firstName.toLowerCase(java.util.Locale.ROOT)
            + "."
            + lastName.toLowerCase(java.util.Locale.ROOT)
            + "@example.com",
        hireDate,
        division,
        jobTitle,
        new BigDecimal(salary),
        "404-555-0101",
        "100 Example Street",
        "Atlanta",
        "GA",
        "30303",
        "Example Contact",
        "404-555-0102");
  }
}
