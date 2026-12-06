package com.companyz.ems.service;

import java.util.Optional;

public interface ApplicationServices {

  Optional<WorkspaceService> signIn(String username, String password);
}
