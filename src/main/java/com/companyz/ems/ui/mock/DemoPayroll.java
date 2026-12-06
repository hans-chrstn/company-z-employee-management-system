package com.companyz.ems.ui.mock;

import com.companyz.ems.ui.model.PayrollRow;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class DemoPayroll {

  private DemoPayroll() {}

  public static List<PayrollRow> create() {
    var employees = DemoEmployees.create();

    var payDates =
        List.of(
            LocalDate.of(2026, 10, 15),
            LocalDate.of(2026, 10, 31),
            LocalDate.of(2026, 11, 15),
            LocalDate.of(2026, 11, 30));

    var payroll = new ArrayList<PayrollRow>();

    int nextPayId = 1;

    for (var payDate : payDates) {
      for (var employee : employees) {
        if (payDate.isBefore(employee.hireDate())) {
          continue;
        }

        var earnings =
            switch (employee.id()) {
              case 1001 -> new BigDecimal("3000.00");
              case 1002 -> new BigDecimal("2400.00");
              case 1003 -> new BigDecimal("3500.00");
              case 1004 -> new BigDecimal("2000.00");
              case 1005 -> new BigDecimal("2000.00");

              default -> throw new IllegalStateException("Unknown demonstration employee.");
            };

        payroll.add(
            new PayrollRow(
                nextPayId++,
                employee.id(),
                payDate,
                earnings,
                deduction(earnings, "0.10"),
                deduction(earnings, "0.0145"),
                deduction(earnings, "0.062"),
                deduction(earnings, "0.04"),
                deduction(earnings, "0.03"),
                new BigDecimal("50.00"),
                employee.jobTitle(),
                employee.division()));
      }
    }

    return List.copyOf(payroll);
  }

  private static BigDecimal deduction(BigDecimal earnings, String rate) {
    return earnings.multiply(new BigDecimal(rate)).setScale(2, RoundingMode.HALF_UP);
  }
}
