package com.companyz.ems;

import com.companyz.ems.security.Role;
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

    showLogin();

    stage.show();
  }

  private void showLogin() {
    loginView = new LoginView(this::signIn);

    navigator.navigate(loginView);
  }

  private void signIn(String username, String password) {
    if (!password.equals("demo")) {
      loginView.showError("Invalid username or password.");
      return;
    }

    switch (username) {
      case "admin" -> showWorkspace(Role.HR_ADMIN);

      case "employee" -> showWorkspace(Role.EMPLOYEE);

      default -> loginView.showError("Invalid username or password.");
    }
  }

  private void showWorkspace(Role role) {
    var shell = new AppShell(role, this::showLogin);

    navigator.navigate(shell);
    loginView = null;
  }

  public static void main(String[] args) {
    launch(args);
  }
}
