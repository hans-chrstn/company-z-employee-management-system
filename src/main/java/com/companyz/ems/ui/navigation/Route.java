package com.companyz.ems.ui.navigation;

import com.companyz.ems.security.Role;
import java.util.Set;

public enum Route {
  DASHBOARD("Dashboard", Role.HR_ADMIN, Role.EMPLOYEE),

  EMPLOYEES("Employees", Role.HR_ADMIN),
  ADD_EMPLOYEE("Add Employee", Role.HR_ADMIN),
  SALARY_MANAGEMENT("Salary Management", Role.HR_ADMIN),
  REPORTS("Reports", Role.HR_ADMIN),

  PERSONAL_INFORMATION("Personal Information", Role.EMPLOYEE),
  PAY_HISTORY("Pay History", Role.EMPLOYEE),

  NEW_HIRES("New Hires", Role.HR_ADMIN, Role.EMPLOYEE);

  private final String title;
  private final Set<Role> allowedRoles;

  Route(String title, Role... allowedRoles) {
    this.title = title;
    this.allowedRoles = Set.of(allowedRoles);
  }

  public String getTitle() {
    return title;
  }

  public boolean isAccessibleBy(Role role) {
    return allowedRoles.contains(role);
  }
}
