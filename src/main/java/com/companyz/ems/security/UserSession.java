package com.companyz.ems.security;

import java.util.Objects;

public record UserSession(String username, Role role, Integer employeeId) {
  public UserSession {
    Objects.requireNonNull(username);
    Objects.requireNonNull(role);

    if (username.isBlank()) {
      throw new IllegalArgumentException("Username cannot be empty.");
    }

    if (role == Role.EMPLOYEE && (employeeId == null || employeeId <= 0)) {
      throw new IllegalArgumentException("An employee session requires a valid employee ID.");
    }
  }

  public boolean isAdmin() {
    return role == Role.HR_ADMIN;
  }
}
