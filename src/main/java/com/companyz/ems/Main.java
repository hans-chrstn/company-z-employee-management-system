package com.companyz.ems;

import com.companyz.ems.database.Database;
import com.companyz.ems.database.SchemaValidator;
import com.companyz.ems.service.ApplicationServices;
import com.companyz.ems.service.DatabaseAccessException;
import com.companyz.ems.service.DatabaseApplicationServices;
import com.companyz.ems.service.WorkspaceService;
import com.companyz.ems.ui.layout.AppShell;
import com.companyz.ems.ui.navigation.Navigator;
import com.companyz.ems.ui.view.LoginView;
import java.sql.SQLException;
import java.util.Optional;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public final class Main extends Application {

  private ApplicationServices services;

  private WorkspaceService activeWorkspace;

  private Navigator navigator;

  private LoginView loginView;

  private Stage stage;

  private String startupError;

  @Override
  public void init() {

    try {

      var database = Database.fromEnvironment();

      try (var connection = database.openConnection()) {

        SchemaValidator.validate(connection);
      }

      services = new DatabaseApplicationServices(database);

    } catch (SQLException exception) {

      System.err.printf(
          "Database startup failed. SQLState: %s, error code: %d%n",
          exception.getSQLState(), exception.getErrorCode());

      if (exception.getErrorCode() == 1049) {

        startupError =
            "The configured database does not exist. "
                + "Run DatabaseSetupTool before launching "
                + "the application.";

      } else {

        startupError =
            "The application could not connect to a compatible "
                + "MySQL database. Check the database configuration "
                + "and run DatabaseSetupTool validate.";
      }

    } catch (IllegalArgumentException | IllegalStateException exception) {

      startupError =
          "The database configuration is missing or invalid. "
              + "Configure COMPANYZ_DB_URL, COMPANYZ_DB_USER "
              + "and COMPANYZ_DB_PASSWORD.";
    }
  }

  @Override
  public void start(Stage stage) {

    this.stage = stage;

    if (startupError != null) {

      showStartupError();

      Platform.exit();

      return;
    }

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

  private void showStartupError() {

    var dialog = new Alert(Alert.AlertType.ERROR);

    dialog.setTitle("Company Z - Startup error");

    dialog.setHeaderText("Unable to start the employee management system");

    dialog.setContentText(startupError);

    dialog.showAndWait();
  }

  private void showLogin() {

    loginView = new LoginView(this::signIn);

    navigator.navigate(loginView);
  }

  private void signIn(String username, String password) {

    var view = loginView;

    if (view == null || view.isDisabled()) {

      return;
    }

    view.setDisable(true);

    Task<Optional<WorkspaceService>> task =
        new Task<>() {

          @Override
          protected Optional<WorkspaceService> call() {

            return services.signIn(username, password);
          }
        };

    task.setOnSucceeded(event -> {
      view.setDisable(false);

      var result = task.getValue();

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

      } catch (DatabaseAccessException exception) {

        workspace.signOut();

        view.showError(exception.getMessage());

      } catch (RuntimeException exception) {

        workspace.signOut();

        System.err.println(
            "Workspace initialization failed: " + exception.getClass().getSimpleName());

        view.showError("The application could not load your workspace.");
      }
    });

    task.setOnFailed(event -> {
      view.setDisable(false);

      if (!stage.isShowing() || loginView != view) {

        return;
      }

      var exception = task.getException();

      if (exception instanceof DatabaseAccessException error) {

        view.showError(error.getMessage());

      } else {

        view.showError("Authentication could not be completed.");
      }
    });

    var thread = new Thread(task, "companyz-authentication");

    thread.setDaemon(true);

    thread.start();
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
