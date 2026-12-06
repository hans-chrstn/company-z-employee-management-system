package com.companyz.ems.ui.view;

import java.util.Objects;
import java.util.function.BiConsumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public final class LoginView extends HBox {

  private final TextField username = new TextField();
  private final PasswordField password = new PasswordField();
  private final Label errorMessage = new Label();

  private final BiConsumer<String, String> onSignIn;

  public LoginView(BiConsumer<String, String> onSignIn) {
    this.onSignIn = Objects.requireNonNull(onSignIn);

    var branding = createBranding();
    var loginForm = createLoginForm();

    HBox.setHgrow(loginForm, Priority.ALWAYS);

    getChildren().addAll(branding, loginForm);
  }

  private VBox createBranding() {
    var company = new Label("COMPANY Z");
    company.setStyle(
        """
        -fx-font-size: 24px;
        -fx-font-weight: bold;
        -fx-text-fill: white;
        """);

    var title = new Label("Employee\nManagement\nSystem");
    title.setStyle(
        """
        -fx-font-size: 38px;
        -fx-font-weight: bold;
        -fx-text-fill: white;
        """);

    var subtitle = new Label("Your workplace, connected.");
    subtitle.setStyle("-fx-text-fill: #94a3b8;");

    var branding = new VBox(24, company, title, subtitle);

    branding.setAlignment(Pos.CENTER_LEFT);
    branding.setPadding(new Insets(48));
    branding.setPrefWidth(440);
    branding.setMinWidth(340);
    branding.setStyle("-fx-background-color: #152238;");

    return branding;
  }

  private StackPane createLoginForm() {
    var title = new Label("Welcome back");
    title.setStyle(
        """
        -fx-font-size: 32px;
        -fx-font-weight: bold;
        -fx-text-fill: #0f172a;
        """);

    var subtitle = new Label("Sign in to your Company Z account.");
    subtitle.setStyle("-fx-text-fill: #64748b;");

    username.setPromptText("Enter your username");
    username.setPrefHeight(42);

    password.setPromptText("Enter your password");
    password.setPrefHeight(42);

    var usernameLabel = new Label("Username");
    usernameLabel.setLabelFor(username);

    var passwordLabel = new Label("Password");
    passwordLabel.setLabelFor(password);

    var usernameGroup = new VBox(8, usernameLabel, username);

    var passwordGroup = new VBox(8, passwordLabel, password);

    errorMessage.setStyle("-fx-text-fill: #dc2626;");
    errorMessage.setWrapText(true);
    errorMessage.setVisible(false);
    errorMessage.setManaged(false);

    var signIn = new Button("Sign in");

    signIn.setMaxWidth(Double.MAX_VALUE);
    signIn.setPrefHeight(44);
    signIn.setDefaultButton(true);
    signIn.setOnAction(event -> submit());

    signIn.setStyle(
        """
        -fx-background-color: #2563eb;
        -fx-text-fill: white;
        -fx-font-size: 14px;
        -fx-font-weight: bold;
        -fx-background-radius: 6px;
        -fx-cursor: hand;
        """);

    var help = new Label("Need access? Contact your HR administrator.");
    help.setStyle(
        """
        -fx-text-fill: #64748b;
        -fx-font-size: 12px;
        """);
    help.setWrapText(true);

    var form =
        new VBox(20, title, subtitle, usernameGroup, passwordGroup, errorMessage, signIn, help);

    form.setMaxWidth(380);
    form.setAlignment(Pos.CENTER_LEFT);

    var container = new StackPane(form);

    container.setPadding(new Insets(40));
    container.setStyle("-fx-background-color: #f8fafc;");

    return container;
  }

  private void submit() {
    if (username.getText().isBlank() || password.getText().isBlank()) {
      showError("Please enter your username and password.");
      return;
    }

    errorMessage.setVisible(false);
    errorMessage.setManaged(false);

    onSignIn.accept(username.getText().strip(), password.getText());

    password.clear();
  }

  public void showError(String message) {
    errorMessage.setText(message);
    errorMessage.setManaged(true);
    errorMessage.setVisible(true);
  }
}
