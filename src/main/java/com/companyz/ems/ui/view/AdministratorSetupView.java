package com.companyz.ems.ui.view;

import com.companyz.ems.database.InitialSetupService;
import com.companyz.ems.database.SetupErrors;
import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.BackgroundTask;
import com.companyz.ems.ui.component.FormField;
import com.companyz.ems.ui.component.Ui;
import com.companyz.ems.ui.layout.SetupLayout;
import com.companyz.ems.ui.theme.Theme;
import java.util.Arrays;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public final class AdministratorSetupView extends BorderPane {

  private final TextField username = new TextField("admin");

  private final PasswordField password = new PasswordField();

  private final PasswordField confirmation = new PasswordField();

  private final CheckBox demoData =
      new CheckBox("Include synthetic demonstration employee and payroll");

  private final Label feedback = Ui.body("");

  private final InitialSetupService service;

  private final Runnable onComplete;

  public AdministratorSetupView(
      InitialSetupService service,
      boolean demoDataAvailable,
      Runnable onComplete,
      Runnable onBack) {

    this.service = service;
    this.onComplete = onComplete;

    username.setPromptText("Administrator username");
    password.setPromptText("Create password");
    confirmation.setPromptText("Confirm password");

    demoData.setWrapText(true);
    demoData.setSelected(false);
    demoData.setVisible(demoDataAvailable);
    demoData.setManaged(demoDataAvailable);

    feedback.setWrapText(true);

    var create =
        new ActionButton(
            "Create administrator account", ActionButton.Variant.PRIMARY, this::createAccount);

    var back = new ActionButton("Change database", ActionButton.Variant.SECONDARY, onBack);

    var connected =
        Ui.label("Database connected and validated", Theme.FONT_LABEL, Theme.SUCCESS, true);

    var form =
        new VBox(
            Theme.SPACE_4,
            connected,
            Ui.label("Create administrator", Theme.FONT_DISPLAY, Theme.TEXT_PRIMARY, true),
            Ui.body("Create the initial HR administrator account."),
            new FormField("Username", username),
            new FormField("Password", password),
            new FormField("Confirm password", confirmation),
            Ui.caption("Use at least 15 characters."),
            demoData,
            feedback,
            create,
            back);

    setCenter(new SetupLayout("Step 2 of 2", form));
  }

  private void createAccount() {

    if (password.getText().length() < 15) {

      showError("Password must contain at least 15 characters.");

      return;
    }

    if (!password.getText().equals(confirmation.getText())) {

      showError("Passwords do not match.");

      return;
    }

    String name = username.getText();

    char[] secret = password.getText().toCharArray();

    boolean seed = demoData.isSelected();

    password.clear();
    confirmation.clear();

    setDisable(true);

    feedback.setText("Creating administrator account...");

    feedback.setStyle("-fx-text-fill: " + Theme.TEXT_SECONDARY + ";");

    BackgroundTask.run(
        () -> {
          try {

            service.createAdministrator(name, secret, seed);

            return null;

          } finally {

            Arrays.fill(secret, '\0');
          }
        },
        ignored -> {
          setDisable(false);

          onComplete.run();
        },
        failure -> {
          setDisable(false);

          showError(SetupErrors.describe(failure));
        });
  }

  private void showError(String message) {

    feedback.setText(message);

    feedback.setStyle("-fx-text-fill: " + Theme.ERROR + ";");
  }
}
