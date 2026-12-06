package com.companyz.ems;

import com.companyz.ems.security.Role;
import com.companyz.ems.security.UserSession;
import com.companyz.ems.ui.layout.AppShell;
import com.companyz.ems.ui.navigation.Navigator;
import com.companyz.ems.ui.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public final class Main extends Application {

  private Navigator navigator;
  private LoginView loginView;

  @Override
  public void start(Stage stage) {
    var scene = new Scene(new StackPane(), 1280, 800);

    navigator = new Navigator(scene);

    stage.setTitle("Company Z - Employee Management System");

    stage.setMinWidth(960);
    stage.setMinHeight(600);

    stage.setScene(scene);

    stage.setOnCloseRequest(event -> {
      if (scene.getRoot() instanceof AppShell shell && !shell.confirmLeave()) {

        event.consume();
      }
    });

    showLogin();

    stage.show();
  }

  private void showLogin() {
    loginView = new LoginView(this::signIn);

    navigator.navigate(loginView);
  }

  private void signIn(String username, String password) {
    // Temporary mock authentication.
    // TODO: Replace with AuthenticationService.

    if (!"demo".equals(password)) {
      loginView.showError("Invalid username or password.");

      return;
    }

    var session =
        switch (username) {
          case "admin" -> new UserSession(username, Role.HR_ADMIN, null);

          case "employee" -> new UserSession(username, Role.EMPLOYEE, 1001);

          default -> null;
        };

    if (session == null) {
      loginView.showError("Invalid username or password.");

      return;
    }

    showWorkspace(session);
  }

  private void showWorkspace(UserSession session) {
    var shell = new AppShell(session, this::showLogin);

    navigator.navigate(shell);

    loginView = null;
  }

  public static void main(String[] args) {
    launch(args);
  }
}
