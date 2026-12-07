package com.companyz.ems.ui.view;

import com.companyz.ems.database.Database;
import com.companyz.ems.database.DatabaseConfiguration;
import com.companyz.ems.database.DatabaseStartup;
import com.companyz.ems.database.InitialSetupService;
import com.companyz.ems.database.SetupErrors;
import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.BackgroundTask;
import com.companyz.ems.ui.component.FormField;
import com.companyz.ems.ui.component.Ui;
import com.companyz.ems.ui.layout.SetupLayout;
import com.companyz.ems.ui.theme.Theme;
import java.util.Objects;
import java.util.function.Consumer;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public final class DatabaseSetupView extends BorderPane {

  private final TextField url = new TextField(DatabaseConfiguration.DEFAULT_URL);

  private final TextField username = new TextField();

  private final PasswordField password = new PasswordField();

  private final CheckBox autoSetup = new CheckBox("Automatically initialize database");

  private final Label feedback = Ui.body("");

  private final ActionButton continueButton;

  private final Consumer<Database> onConnected;

  private DatabaseConfiguration verifiedConfiguration;

  public DatabaseSetupView(String initialMessage, Consumer<Database> onConnected) {

    this.onConnected = Objects.requireNonNull(onConnected);

    username.setPromptText("MySQL username");
    password.setPromptText("MySQL password");

    autoSetup.setSelected(true);

    try {

      var saved = DatabaseConfiguration.load();

      url.setText(saved.url());

      username.setText(saved.username());

      autoSetup.setSelected(saved.autoSetupEnabled());

    } catch (RuntimeException ignored) {
    }

    feedback.setWrapText(true);

    continueButton =
        new ActionButton("Continue", ActionButton.Variant.PRIMARY, this::continueSetup);

    continueButton.setDisable(true);

    var verifyButton =
        new ActionButton(
            "Test connection and initialize",
            ActionButton.Variant.SECONDARY,
            this::verifyConnection);

    var form =
        new VBox(
            Theme.SPACE_4,
            Ui.label("Connect your database", Theme.FONT_DISPLAY, Theme.TEXT_PRIMARY, true),
            Ui.body("Connect to MySQL before setting up your workspace."),
            new FormField("Database URL", url),
            new FormField("MySQL username", username),
            new FormField("MySQL password", password),
            autoSetup,
            Ui.caption("Automatic setup creates missing tables and applies supported migrations."),
            verifyButton,
            feedback,
            continueButton,
            Ui.caption("Verified settings are saved locally in database.properties."));

    setCenter(new SetupLayout("Step 1 of 2", form));

    url.textProperty().addListener((observable, oldValue, newValue) -> invalidate());

    username.textProperty().addListener((observable, oldValue, newValue) -> invalidate());

    password.textProperty().addListener((observable, oldValue, newValue) -> invalidate());

    autoSetup.selectedProperty().addListener((observable, oldValue, newValue) -> invalidate());

    showFeedback(initialMessage, Theme.TEXT_SECONDARY);
  }

  private void invalidate() {

    verifiedConfiguration = null;

    continueButton.setDisable(true);

    showFeedback("Connection has not been verified.", Theme.TEXT_SECONDARY);
  }

  private void verifyConnection() {

    invalidate();

    DatabaseConfiguration configuration;

    try {

      configuration =
          DatabaseConfiguration.fromInput(
              url.getText(), username.getText(), password.getText(), autoSetup.isSelected());

    } catch (RuntimeException exception) {

      showFeedback(SetupErrors.describe(exception), Theme.ERROR);

      return;
    }

    setDisable(true);

    showFeedback("Connecting and validating the database...", Theme.TEXT_SECONDARY);

    BackgroundTask.run(
        () -> {
          var database = DatabaseStartup.open(configuration);

          new InitialSetupService(database).inspect();

          return database;
        },
        database -> {
          setDisable(false);

          verifiedConfiguration = configuration;

          continueButton.setDisable(false);

          showFeedback("Database connection and schema verified.", Theme.SUCCESS);
        },
        failure -> {
          setDisable(false);

          showFeedback(SetupErrors.describe(failure), Theme.ERROR);
        });
  }

  private void continueSetup() {

    var configuration = verifiedConfiguration;

    if (configuration == null) {

      return;
    }

    setDisable(true);

    showFeedback("Saving verified configuration...", Theme.TEXT_SECONDARY);

    BackgroundTask.run(
        () -> {
          var database = DatabaseStartup.open(configuration);

          new InitialSetupService(database).inspect();

          configuration.save();

          return database;
        },
        database -> {
          password.clear();

          setDisable(false);

          onConnected.accept(database);
        },
        failure -> {
          setDisable(false);

          verifiedConfiguration = null;

          continueButton.setDisable(true);

          showFeedback(SetupErrors.describe(failure), Theme.ERROR);
        });
  }

  private void showFeedback(String message, String color) {

    feedback.setText(message);

    feedback.setStyle("-fx-text-fill: " + color + ";");
  }
}
