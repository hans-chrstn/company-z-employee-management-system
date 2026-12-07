package com.companyz.ems;

import com.companyz.ems.database.Database;
import com.companyz.ems.database.DatabaseStartup;
import com.companyz.ems.database.InitialSetupService;
import com.companyz.ems.database.SetupErrors;
import com.companyz.ems.service.ApplicationServices;
import com.companyz.ems.service.DatabaseAccessException;
import com.companyz.ems.service.DatabaseApplicationServices;
import com.companyz.ems.service.DemoApplicationServices;
import com.companyz.ems.service.WorkspaceService;
import com.companyz.ems.ui.component.BackgroundTask;
import com.companyz.ems.ui.component.Ui;
import com.companyz.ems.ui.layout.AppShell;
import com.companyz.ems.ui.navigation.Navigator;
import com.companyz.ems.ui.view.AdministratorSetupView;
import com.companyz.ems.ui.view.DatabaseSetupView;
import com.companyz.ems.ui.view.LoginView;
import java.sql.SQLException;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public final class Main extends Application {

  private record PreparedWorkspace(
      InitialSetupService setup, InitialSetupService.State state, ApplicationServices services) {}

  private ApplicationServices services;

  private WorkspaceService activeWorkspace;

  private Navigator navigator;

  private LoginView loginView;

  private Stage stage;

  @Override
  public void start(Stage stage) {

    this.stage = stage;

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

    showLoading();

    stage.show();

    if (Boolean.getBoolean("companyz.demo")) {

      stage.setTitle("Company Z - OFFLINE DEMO (Synthetic Data)");

      services = new DemoApplicationServices();

      showLogin();

      return;
    }

    BackgroundTask.run(
        () -> prepare(DatabaseStartup.open()),
        this::openPreparedWorkspace,
        failure -> {
          if (stage.isShowing()) {

            showDatabaseSetup(SetupErrors.describe(failure));
          }
        });
  }

  private PreparedWorkspace prepare(Database database) throws SQLException {

    var setup = new InitialSetupService(database);

    return new PreparedWorkspace(setup, setup.inspect(), new DatabaseApplicationServices(database));
  }

  private void showLoading() {

    var content =
        new VBox(12, Ui.sectionTitle("Company Z"), Ui.body("Checking database configuration..."));

    content.setAlignment(Pos.CENTER);

    navigator.navigate(content);
  }

  private void showDatabaseSetup(String message) {

    services = null;
    loginView = null;

    navigator.navigate(
        new DatabaseSetupView(
            message,
            database -> {
              showLoading();

              BackgroundTask.run(
                  () -> prepare(database),
                  this::openPreparedWorkspace,
                  failure -> {
                    if (stage.isShowing()) {

                      showDatabaseSetup(SetupErrors.describe(failure));
                    }
                  });
            }));
  }

  private void openPreparedWorkspace(PreparedWorkspace prepared) {

    if (!stage.isShowing()) {

      return;
    }

    services = prepared.services();

    if (prepared.state().administratorSetupRequired()) {

      navigator.navigate(
          new AdministratorSetupView(
              prepared.setup(),
              prepared.state().demoDataAvailable(),
              this::showLogin,
              () -> showDatabaseSetup("Configure your MySQL connection.")));

    } else {

      showLogin();
    }
  }

  private void showLogin() {

    if (!stage.isShowing()) {

      return;
    }

    loginView = new LoginView(this::signIn);

    navigator.navigate(loginView);
  }

  private void signIn(String username, String password) {

    var view = loginView;

    if (view == null || view.isDisabled()) {

      return;
    }

    view.setDisable(true);

    BackgroundTask.run(
        () -> services.signIn(username, password),
        result -> {
          view.setDisable(false);

          if (!stage.isShowing() || loginView != view) {

            result.ifPresent(WorkspaceService::signOut);

            return;
          }

          if (result.isEmpty()) {

            view.showError("Invalid username or password.");

            return;
          }

          var workspace = result.get();

          try {

            showWorkspace(workspace);

          } catch (RuntimeException exception) {

            workspace.signOut();

            view.showError("The application could not load your workspace.");
          }
        },
        failure -> {
          view.setDisable(false);

          if (!stage.isShowing() || loginView != view) {

            return;
          }

          if (failure instanceof DatabaseAccessException error) {

            view.showError(error.getMessage());

          } else {

            view.showError("Authentication could not be completed.");
          }
        });
  }

  private void showWorkspace(WorkspaceService workspace) {

    var shell =
        new AppShell(
            workspace,
            () -> {
              endSession();

              showLogin();
            });

    navigator.navigate(shell);

    activeWorkspace = workspace;

    loginView = null;
  }

  private void endSession() {

    if (activeWorkspace != null) {

      activeWorkspace.signOut();

      activeWorkspace = null;
    }
  }

  @Override
  public void stop() {

    endSession();
  }

  public static void main(String[] args) {

    launch(args);
  }
}
