package com.companyz.ems.repository;

import com.companyz.ems.database.Database;
import com.companyz.ems.ui.model.PayrollRow;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class PayrollRepository {

  private static final String PAYROLL_SELECT =
      """
      SELECT
          p.payID,
          p.empID,
          p.pay_date,
          p.earnings,
          p.fed_tax,
          p.fed_med,
          p.fed_SS,
          p.state_tax,
          p.retire_401k,
          p.health_care,

          dv.division_name,
          jt.job_title,

          COALESCE(dv.assignment_count, 0)
              AS division_count,

          COALESCE(jt.assignment_count, 0)
              AS job_title_count

      FROM payroll p

      LEFT JOIN (
          SELECT
              ed.empid,
              COUNT(*) AS assignment_count,
              MAX(d.Name) AS division_name
          FROM employee_division ed
          JOIN division d
              ON d.divID = ed.divID
          GROUP BY ed.empid
      ) dv ON dv.empid = p.empID

      LEFT JOIN (
          SELECT
              ej.empID,
              COUNT(*) AS assignment_count,
              MAX(j.job_title) AS job_title
          FROM employee_job_titles ej
          JOIN job_titles j
              ON j.job_titleID = ej.job_titleID
          GROUP BY ej.empID
      ) jt ON jt.empID = p.empID
      """;

  private static final String ORDER_BY =
      """
      ORDER BY p.pay_date DESC, p.payID DESC
      """;

  private final Database database;

  public PayrollRepository(Database database) {
    this.database = Objects.requireNonNull(database);
  }

  public List<PayrollRow> findAll() throws SQLException {

    return queryPayroll(PAYROLL_SELECT + ORDER_BY, null);
  }

  public List<PayrollRow> findByEmployeeId(int employeeId) throws SQLException {

    if (employeeId <= 0) {

      throw new IllegalArgumentException("Invalid employee ID.");
    }

    String sql = PAYROLL_SELECT + " WHERE p.empID = ? " + ORDER_BY;

    return queryPayroll(sql, employeeId);
  }

  private List<PayrollRow> queryPayroll(String sql, Integer employeeId) throws SQLException {

    var payroll = new ArrayList<PayrollRow>();

    try (var connection = database.openConnection();
        var statement = connection.prepareStatement(sql)) {

      if (employeeId != null) {

        statement.setInt(1, employeeId);
      }

      try (var result = statement.executeQuery()) {

        while (result.next()) {

          payroll.add(mapPayroll(result));
        }
      }
    }

    return List.copyOf(payroll);
  }

  private static PayrollRow mapPayroll(ResultSet result) throws SQLException {

    int payId = result.getInt("payID");

    int employeeId = result.getInt("empID");

    validateAssignments(result, employeeId);

    var payDate = result.getObject("pay_date", LocalDate.class);

    if (payDate == null) {

      throw new SQLException("Payroll statement #" + payId + " has no pay date.");
    }

    return new PayrollRow(
        payId,
        employeeId,
        payDate,
        requiredAmount(result, "earnings", payId),
        requiredAmount(result, "fed_tax", payId),
        requiredAmount(result, "fed_med", payId),
        requiredAmount(result, "fed_SS", payId),
        requiredAmount(result, "state_tax", payId),
        requiredAmount(result, "retire_401k", payId),
        requiredAmount(result, "health_care", payId),
        assignmentName(result.getString("job_title")),
        assignmentName(result.getString("division_name")));
  }

  private static void validateAssignments(ResultSet result, int employeeId) throws SQLException {

    if (result.getInt("division_count") > 1 || result.getInt("job_title_count") > 1) {

      throw new SQLException(
          "Employee #"
              + employeeId
              + " has multiple employment assignments. "
              + "Payroll reporting requires one reporting "
              + "division and job title.");
    }
  }

  private static BigDecimal requiredAmount(ResultSet result, String column, int payId)
      throws SQLException {

    var amount = result.getBigDecimal(column);

    if (amount == null) {

      throw new SQLException(
          "Payroll statement #" + payId + " has a missing amount in " + column + ".");
    }

    return amount;
  }

  private static String assignmentName(String value) {

    if (value == null || value.isBlank()) {
      return "Unassigned";
    }

    return value;
  }
}
