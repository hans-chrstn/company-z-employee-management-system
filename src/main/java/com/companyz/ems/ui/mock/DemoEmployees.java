package com.companyz.ems.ui.mock;

import com.companyz.ems.ui.model.EmployeeRow;
import java.time.LocalDate;
import java.util.List;

public final class DemoEmployees {

  private DemoEmployees() {}

  public static List<EmployeeRow> create() {
    return List.of(
        new EmployeeRow(
            1001,
            "Alex Morgan",
            LocalDate.of(1995, 4, 12),
            "000-00-1001",
            "Engineering",
            "Software Developer"),
        new EmployeeRow(
            1002, "Jamie Smith", LocalDate.of(1992, 8, 21), "000-00-1002", "Finance", "Accountant"),
        new EmployeeRow(
            1003, "Taylor Lee", LocalDate.of(1988, 2, 15), "000-00-1003", "Operations", "Manager"),
        new EmployeeRow(
            1004,
            "Jordan Davis",
            LocalDate.of(1998, 10, 3),
            "000-00-1004",
            "Human Resources",
            "HR Specialist"),
        new EmployeeRow(
            1005,
            "Casey Wilson",
            LocalDate.of(1996, 6, 18),
            "000-00-1005",
            "Marketing",
            "Marketing Analyst"));
  }
}
