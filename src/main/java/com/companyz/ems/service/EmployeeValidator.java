package com.companyz.ems.service;

import com.companyz.ems.ui.model.EmployeeRow;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public final class EmployeeValidator {

  private static final BigDecimal MAX_SALARY = new BigDecimal("99999999.99");

  private EmployeeValidator() {}

  public static void validate(EmployeeRow employee) {

    Objects.requireNonNull(employee);

    requireText(employee.firstName(), "First name", 65);
    requireText(employee.lastName(), "Last name", 65);
    requireText(employee.email(), "Email", 65);

    requireText(employee.division(), "Division", 100);
    requireText(employee.jobTitle(), "Job title", 125);

    requireText(employee.street(), "Street", 150);
    requireText(employee.city(), "City", 100);
    requireText(employee.state(), "State", 2);
    requireText(employee.zip(), "ZIP code", 10);

    requireText(employee.emergencyContactName(), "Emergency contact name", 130);

    validatePhone(employee.phone(), "Phone number");

    validatePhone(employee.emergencyContactPhone(), "Emergency contact phone");

    validateDates(employee);
    validateSalary(employee.salary());

    normalizeSsn(employee.ssn());

    if (!employee.email().strip().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {

      throw new IllegalArgumentException("Enter a valid email address.");
    }

    if (!employee.state().strip().matches("[A-Za-z]{2}")) {

      throw new IllegalArgumentException("State must contain two letters.");
    }

    if (!employee.zip().strip().matches("\\d{5}(-\\d{4})?")) {

      throw new IllegalArgumentException("Enter a valid ZIP code.");
    }
  }

  public static void validateSalary(BigDecimal salary) {

    if (salary == null
        || salary.signum() <= 0
        || salary.compareTo(MAX_SALARY) > 0
        || salary.stripTrailingZeros().scale() > 2) {

      throw new IllegalArgumentException(
          "Salary must be between 0.01 and 99999999.99 " + "with at most two decimal places.");
    }
  }

  public static String normalizeSsn(String ssn) {

    if (ssn == null || !ssn.strip().matches("(\\d{9}|\\d{3}-\\d{2}-\\d{4})")) {

      throw new IllegalArgumentException("SSN must contain nine digits.");
    }

    return ssn.strip().replace("-", "");
  }

  private static void validateDates(EmployeeRow employee) {

    var birth = employee.dateOfBirth();
    var hire = employee.hireDate();

    if (birth == null) {
      throw new IllegalArgumentException("Date of birth is required.");
    }

    if (birth.isAfter(LocalDate.now())) {
      throw new IllegalArgumentException("Date of birth cannot be in the future.");
    }

    if (hire == null) {
      throw new IllegalArgumentException("Hire date is required.");
    }

    if (hire.isBefore(birth)) {
      throw new IllegalArgumentException("Hire date cannot precede date of birth.");
    }
  }

  private static void validatePhone(String phone, String label) {

    requireText(phone, label, 20);

    if (!phone.matches("[0-9+().\\-\\s]+")) {

      throw new IllegalArgumentException(label + " contains invalid characters.");
    }

    var digits = phone.replaceAll("\\D", "");

    if (digits.length() < 7 || digits.length() > 15) {

      throw new IllegalArgumentException(label + " must contain 7 to 15 digits.");
    }
  }

  private static void requireText(String value, String label, int maximumLength) {

    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException(label + " is required.");
    }

    if (value.strip().length() > maximumLength) {

      throw new IllegalArgumentException(
          label + " cannot exceed " + maximumLength + " characters.");
    }
  }
}
