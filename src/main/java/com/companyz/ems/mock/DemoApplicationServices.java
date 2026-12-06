package com.companyz.ems.mock;

import com.companyz.ems.security.Role;
import com.companyz.ems.security.UserSession;
import com.companyz.ems.service.ApplicationServices;
import com.companyz.ems.service.WorkspaceService;
import java.util.Optional;

public final class DemoApplicationServices implements ApplicationServices {

  @Override
  public Optional<WorkspaceService> signIn(String username, String password) {

    if (!"demo".equals(password)) {
      return Optional.empty();
    }

    UserSession session =
        switch (username) {
          case "admin" -> new UserSession(username, Role.HR_ADMIN, null);

          case "employee" -> new UserSession(username, Role.EMPLOYEE, 1001);

          default -> null;
        };

    if (session == null) {
      return Optional.empty();
    }

    return Optional.of(new DemoWorkspaceService(session));
  }
}
