package com.companyz.ems;

import com.companyz.ems.mock.DemoApplicationServices;
import com.companyz.ems.service.ApplicationServices;
import com.companyz.ems.service.WorkspaceService;
import com.companyz.ems.ui.layout.AppShell;
import com.companyz.ems.ui.navigation.Navigator;
import com.companyz.ems.ui.view.LoginView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public final class Main extends Application {

  private ApplicationServices services;

  private Navigator navigator;
  private LoginView loginView;

  @Override
  public void start(Stage stage) {

    boolean demoEnabled = "true".equalsIgnoreCase(System.getenv("COMPANYZ_DEMO"));

    if (!demoEnabled) {
      System.err.println(
          "No production backend is configured. "
              + "Set COMPANYZ_DEMO=true to launch the demonstration.");

      Platform.exit();
      return;
    }

    services = new DemoApplicationServices();

    var scene = new Scene(new StackPane(), 1280, 800);

    navigator = new Navigator(scene);

    stage.setTitle("Company Z - Employee Management System (Demo)");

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

    var workspace = services.signIn(username, password);

    if (workspace.isEmpty()) {
      loginView.showError("Invalid username or password.");

      return;
    }

    showWorkspace(workspace.get());
  }

  private void showWorkspace(WorkspaceService workspace) {

    var shell = new AppShell(workspace, this::showLogin);

    navigator.navigate(shell);

    loginView = null;
  }

  public static void main(String[] args) {
    launch(args);
  }
}
