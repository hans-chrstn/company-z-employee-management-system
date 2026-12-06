package com.companyz.ems.ui.view;

import com.companyz.ems.ui.animation.Motion;
import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.theme.Theme;
import java.util.Objects;
import java.util.function.BiConsumer;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public final class LoginView extends BorderPane {

  private static final double FORM_WIDTH = 380;
  private static final double INPUT_HEIGHT = 44;

  private static final PseudoClass INVALID = PseudoClass.getPseudoClass("invalid");

  private final TextField username = new TextField();

  private final PasswordField password = new PasswordField();

  private final TextField visiblePassword = new TextField();

  private final Label passwordLabel = new Label("Password");

  private final Label errorMessage = new Label();

  private final BiConsumer<String, String> onSignIn;

  private final ActionButton visibilityButton;

  private boolean passwordVisible;

  private Timeline feedbackAnimation;

  public LoginView(BiConsumer<String, String> onSignIn) {
    this.onSignIn = Objects.requireNonNull(onSignIn);

    visibilityButton =
        new ActionButton("Show", ActionButton.Variant.SECONDARY, this::togglePasswordVisibility);

    configureLayout();
    configureInputs();
    configureFeedback();
    configureListeners();

    setTop(createBranding());
    setCenter(createLoginContent());
    setBottom(createFooter());

    setPasswordVisible(false);
  }

  private void configureLayout() {
    setStyle(
        """
        -fx-background-color: %s;
        """
            .formatted(Theme.SURFACE));

    setPadding(new Insets(Theme.SPACE_6, Theme.SPACE_8, Theme.SPACE_4, Theme.SPACE_8));
  }

  private HBox createBranding() {
    var mark = new Label("Z");

    mark.setAlignment(Pos.CENTER);

    mark.setMinSize(40, 40);
    mark.setPrefSize(40, 40);
    mark.setMaxSize(40, 40);

    mark.setStyle(
        """
        -fx-background-color: %s;
        -fx-background-radius: 8px;
        -fx-text-fill: %s;
        -fx-font-size: 24px;
        -fx-font-weight: bold;
        """
            .formatted(Theme.PRIMARY, Theme.TEXT_ON_PRIMARY));

    var company = createLabel("Company Z", 16, Theme.TEXT_PRIMARY, true);

    var product =
        createLabel("Employee management", Theme.FONT_CAPTION, Theme.TEXT_SECONDARY, false);

    var identity = new VBox(Theme.SPACE_1, company, product);

    var branding = new HBox(Theme.SPACE_3, mark, identity);

    branding.setAlignment(Pos.CENTER_LEFT);

    return branding;
  }

  private void configureInputs() {
    username.setPromptText("Enter your username");

    password.setPromptText("Enter your password");

    visiblePassword.setPromptText("Enter your password");

    username.setAccessibleText("Username");
    password.setAccessibleText("Password");
    visiblePassword.setAccessibleText("Password");

    for (var input : new TextField[] {username, password, visiblePassword}) {
      input.setMinHeight(INPUT_HEIGHT);
      input.setPrefHeight(INPUT_HEIGHT);
      input.setMaxWidth(Double.MAX_VALUE);
    }

    // Both password controls represent the same value.
    password.textProperty().bindBidirectional(visiblePassword.textProperty());

    username.setOnAction(event -> activePasswordField().requestFocus());

    password.setOnAction(event -> submit());

    visiblePassword.setOnAction(event -> submit());

    visibilityButton.setMinSize(76, INPUT_HEIGHT);
    visibilityButton.setPrefSize(76, INPUT_HEIGHT);
    visibilityButton.setMaxWidth(76);
    visibilityButton.setWrapText(false);
  }

  private void configureListeners() {
    username.textProperty().addListener((observable, previous, current) -> clearFeedback());

    password.textProperty().addListener((observable, previous, current) -> clearFeedback());

    sceneProperty()
        .addListener((observable, previous, current) -> {
          if (current == null) {
            Motion.stop(feedbackAnimation);
            feedbackAnimation = null;
          }
        });
  }

  private StackPane createLoginContent() {
    var form = createLoginForm();

    var container = new StackPane(form);

    container.setAlignment(Pos.CENTER);

    container.setPadding(new Insets(Theme.SPACE_4, 0, Theme.SPACE_4, 0));

    return container;
  }

  private VBox createLoginForm() {
    var title = createLabel("Sign in", Theme.FONT_DISPLAY, Theme.TEXT_PRIMARY, true);

    var description =
        createLabel(
            "Access your Company Z employee account.",
            Theme.FONT_BODY,
            Theme.TEXT_SECONDARY,
            false);

    var heading = new VBox(Theme.SPACE_2, title, description);

    var fields = new VBox(Theme.SPACE_4, createUsernameField(), createPasswordField());

    var signIn = new ActionButton("Sign in", ActionButton.Variant.PRIMARY, this::submit);

    signIn.setMinHeight(INPUT_HEIGHT);
    signIn.setPrefHeight(INPUT_HEIGHT);
    signIn.setMaxWidth(Double.MAX_VALUE);
    signIn.setDefaultButton(true);

    var submission = new VBox(Theme.SPACE_2, errorMessage, signIn);

    var help =
        createLabel(
            "Need access? Contact your HR administrator.",
            Theme.FONT_CAPTION,
            Theme.TEXT_SECONDARY,
            false);

    help.setMaxWidth(Double.MAX_VALUE);
    help.setAlignment(Pos.CENTER);

    var form = new VBox(Theme.SPACE_5, heading, fields, submission, help);

    form.setFillWidth(true);
    form.setMaxWidth(FORM_WIDTH);
    form.setPrefWidth(FORM_WIDTH);
    form.setMinWidth(0);

    form.setMaxHeight(Region.USE_PREF_SIZE);

    form.setAlignment(Pos.CENTER_LEFT);

    return form;
  }

  private VBox createUsernameField() {
    var label = createLabel("Username", Theme.FONT_LABEL, Theme.TEXT_PRIMARY, true);

    label.setLabelFor(username);

    return new VBox(Theme.SPACE_2, label, username);
  }

  private VBox createPasswordField() {
    passwordLabel.setStyle(
        """
        -fx-font-size: %dpx;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.FONT_LABEL, Theme.TEXT_PRIMARY));

    var input = new StackPane(password, visiblePassword);

    input.setMinWidth(0);
    input.setMaxWidth(Double.MAX_VALUE);

    HBox.setHgrow(input, Priority.ALWAYS);

    var controls = new HBox(Theme.SPACE_2, input, visibilityButton);

    controls.setAlignment(Pos.CENTER_LEFT);

    return new VBox(Theme.SPACE_2, passwordLabel, controls);
  }

  private VBox createFooter() {
    var divider = new Region();

    divider.setMinHeight(1);
    divider.setPrefHeight(1);
    divider.setMaxHeight(1);

    divider.setStyle(
        """
        -fx-background-color: %s;
        """
            .formatted(Theme.BORDER));

    var accounts =
        createLabel(
            "Demo accounts: admin or employee", Theme.FONT_CAPTION, Theme.TEXT_SECONDARY, false);

    var credentials =
        createLabel("Password: demo", Theme.FONT_CAPTION, Theme.TEXT_SECONDARY, false);

    var details = new VBox(Theme.SPACE_1, accounts, credentials);

    details.setAlignment(Pos.CENTER);

    var footer = new VBox(Theme.SPACE_3, divider, details);

    footer.setAlignment(Pos.CENTER);

    return footer;
  }

  private void togglePasswordVisibility() {
    setPasswordVisible(!passwordVisible);
  }

  private void setPasswordVisible(boolean visible) {
    int caretPosition = activePasswordField().getCaretPosition();

    passwordVisible = visible;

    password.setVisible(!visible);
    password.setManaged(!visible);

    password.setFocusTraversable(!visible);

    visiblePassword.setVisible(visible);
    visiblePassword.setManaged(visible);

    visiblePassword.setFocusTraversable(visible);

    passwordLabel.setLabelFor(activePasswordField());

    visibilityButton.setText(visible ? "Hide" : "Show");

    visibilityButton.setAccessibleText(visible ? "Hide password" : "Show password");

    activePasswordField().positionCaret(caretPosition);
  }

  private TextField activePasswordField() {
    return passwordVisible ? visiblePassword : password;
  }

  private void configureFeedback() {
    errorMessage.setWrapText(true);

    errorMessage.setMaxWidth(Double.MAX_VALUE);

    // Reserve space to prevent the button from
    // shifting when a validation message appears.
    errorMessage.setMinHeight(Theme.SPACE_6);

    errorMessage.setStyle(
        """
        -fx-font-size: %dpx;
        -fx-text-fill: %s;
        """
            .formatted(Theme.FONT_LABEL, Theme.ERROR));

    errorMessage.setVisible(false);

    // Keep the feedback area in the layout.
    errorMessage.setManaged(true);
  }

  private void submit() {
    clearFeedback();

    String enteredUsername = username.getText().strip();

    String enteredPassword = password.getText();

    boolean missingUsername = enteredUsername.isBlank();

    boolean missingPassword = enteredPassword.isBlank();

    username.pseudoClassStateChanged(INVALID, missingUsername);

    setPasswordInvalid(missingPassword);

    if (missingUsername || missingPassword) {

      if (missingUsername && missingPassword) {
        showError("Enter your username and password.");

        username.requestFocus();

      } else if (missingUsername) {
        showError("Enter your username.");

        username.requestFocus();

      } else {
        showError("Enter your password.");

        activePasswordField().requestFocus();
      }

      return;
    }

    // Clear the controls before authentication so
    // an authentication error is not cleared by
    // the input-change listeners afterward.
    setPasswordVisible(false);
    password.clear();

    onSignIn.accept(enteredUsername, enteredPassword);
  }

  private void setPasswordInvalid(boolean invalid) {
    password.pseudoClassStateChanged(INVALID, invalid);

    visiblePassword.pseudoClassStateChanged(INVALID, invalid);
  }

  private void clearFeedback() {
    Motion.stop(feedbackAnimation);

    feedbackAnimation = null;

    errorMessage.setText("");
    errorMessage.setVisible(false);
    errorMessage.setOpacity(1);

    username.pseudoClassStateChanged(INVALID, false);

    setPasswordInvalid(false);
  }

  public void showError(String message) {
    Objects.requireNonNull(message);

    Motion.stop(feedbackAnimation);

    feedbackAnimation = null;

    errorMessage.setText(message);
    errorMessage.setVisible(true);

    if (Motion.isReducedMotion() || getScene() == null) {
      errorMessage.setOpacity(1);
      return;
    }

    errorMessage.setOpacity(0.4);

    feedbackAnimation =
        new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(errorMessage.opacityProperty(), 0.4)),
            new KeyFrame(
                Motion.HOVER, new KeyValue(errorMessage.opacityProperty(), 1.0, Motion.EASE_OUT)));

    feedbackAnimation.play();
  }

  private Label createLabel(String text, int size, String color, boolean bold) {
    var label = new Label(text);

    label.setWrapText(true);

    label.setStyle(
        """
        -fx-font-size: %dpx;
        -fx-text-fill: %s;
        -fx-font-weight: %s;
        """
            .formatted(size, color, bold ? "bold" : "normal"));

    return label;
  }
}
