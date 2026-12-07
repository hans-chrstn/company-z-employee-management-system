package com.companyz.ems.ui.view;

import com.companyz.ems.ui.component.FormField;
import com.companyz.ems.ui.component.Ui;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.theme.Theme;
import java.util.List;
import java.util.Optional;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.StringConverter;

public final class EmployeeAccountDialog {

  public record Request(int employeeId, String username, char[] password) {}

  private EmployeeAccountDialog() {}

  public static Optional<Request> show(Window owner, List<EmployeeRow> employees) {

    var employee = new ComboBox<EmployeeRow>();

    employee.getItems().setAll(employees);

    employee.setPromptText("Select an employee");

    employee.setConverter(
        new StringConverter<>() {

          @Override
          public String toString(EmployeeRow row) {

            return row == null ? "" : row.name() + " (#" + row.id() + ")";
          }

          @Override
          public EmployeeRow fromString(String value) {

            throw new UnsupportedOperationException();
          }
        });

    var username = new TextField();

    var password = new PasswordField();

    var confirmation = new PasswordField();

    var feedback = Ui.body("");

    feedback.setStyle("-fx-text-fill: " + Theme.ERROR + ";");

    feedback.setWrapText(true);

    var create = new ButtonType("Create account", ButtonBar.ButtonData.OK_DONE);

    var dialog = new Dialog<Request>();

    dialog.initOwner(owner);

    dialog.setTitle("Create employee login");

    var pane = dialog.getDialogPane();

    Ui.configureDialog(pane);

    pane.getButtonTypes().addAll(create, ButtonType.CANCEL);

    pane.setPrefWidth(460);

    pane.setContent(
        new VBox(
            Theme.SPACE_3,
            Ui.sectionTitle("Employee login account"),
            new FormField("Employee", employee),
            new FormField("Username", username),
            new FormField("Password", password),
            new FormField("Confirm password", confirmation),
            Ui.caption("Use at least 15 characters. Accounts are linked to one employee."),
            feedback));

    var button = (Button) pane.lookupButton(create);

    button.getStyleClass().add("action-primary");

    button.addEventFilter(
        javafx.event.ActionEvent.ACTION,
        event -> {
          if (employee.getValue() == null || username.getText().isBlank()) {

            feedback.setText("Select an employee and enter a username.");

            event.consume();

          } else if (password.getText().length() < 15) {

            feedback.setText("Password must contain at least 15 characters.");

            event.consume();

          } else if (!password.getText().equals(confirmation.getText())) {

            feedback.setText("Passwords do not match.");

            event.consume();
          }
        });

    dialog.setResultConverter(selected ->
        selected == create
            ? new Request(
                employee.getValue().id(), username.getText(), password.getText().toCharArray())
            : null);

    try {

      return dialog.showAndWait();

    } finally {

      password.clear();

      confirmation.clear();
    }
  }
}
