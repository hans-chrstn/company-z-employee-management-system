package com.companyz.ems.ui.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PayrollRow(
    int payId,
    int employeeId,
    LocalDate payDate,
    BigDecimal earnings,
    BigDecimal federalTax,
    BigDecimal medicare,
    BigDecimal socialSecurity,
    BigDecimal stateTax,
    BigDecimal retirement,
    BigDecimal healthCare,
    String jobTitle,
    String division) {
  public BigDecimal totalDeductions() {
    return federalTax
        .add(medicare)
        .add(socialSecurity)
        .add(stateTax)
        .add(retirement)
        .add(healthCare);
  }

  public BigDecimal netPay() {
    return earnings.subtract(totalDeductions());
  }
}
