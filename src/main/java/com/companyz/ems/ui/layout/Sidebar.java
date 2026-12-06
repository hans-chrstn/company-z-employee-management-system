package com.companyz.ems.ui.layout;

import com.companyz.ems.security.Role;
import com.companyz.ems.ui.theme.Theme;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public final class Sidebar extends VBox {

  private final Map<String, Button> navigationButtons = new LinkedHashMap<>();

  private final Consumer<String> onNavigate;

  private String activePage = "Dashboard";

  public Sidebar(Role role, Consumer<String> onNavigate, Runnable onSignOut) {
    this.onNavigate = Objects.requireNonNull(onNavigate);
    Objects.requireNonNull(onSignOut);

    setPrefWidth(240);
    setMinWidth(240);
    setMaxWidth(240);
    setSpacing(8);
    setPadding(new Insets(20, 12, 16, 12));

    setStyle("-fx-background-color: " + Theme.SIDEBAR + ";");

    getChildren().addAll(createBranding(), new Separator(), createSectionLabel("WORKSPACE"));

    addNavigationButton("Dashboard");

    switch (role) {
      case HR_ADMIN -> {
        addNavigationButton("Employees");
        addNavigationButton("Add Employee");
        addNavigationButton("Salary Management");
        addNavigationButton("Reports");
      }

      case EMPLOYEE -> {
        addNavigationButton("Personal Information");
        addNavigationButton("Pay History");
        addNavigationButton("New Hires");
      }
    }

    var spacer = new Region();
    VBox.setVgrow(spacer, Priority.ALWAYS);

    getChildren().addAll(spacer, new Separator(), createAccountSection(role, onSignOut));

    refreshNavigationStyles();
  }

  private VBox createBranding() {
    var title = new Label("COMPANY Z");

    title.setStyle(
        """
        -fx-font-size: 22px;
        -fx-font-weight: bold;
        -fx-text-fill: white;
        """);

    var subtitle = new Label("Employee Management");

    subtitle.setStyle(
        """
        -fx-font-size: 12px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_MUTED));

    var branding = new VBox(4, title, subtitle);
    branding.setPadding(new Insets(8, 8, 20, 8));

    return branding;
  }

  private Label createSectionLabel(String text) {
    var label = new Label(text);

    label.setPadding(new Insets(16, 10, 6, 10));

    label.setStyle(
        """
        -fx-font-size: 11px;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_MUTED));

    return label;
  }

  private void addNavigationButton(String page) {
    var button = new Button(page);

    button.setAlignment(Pos.CENTER_LEFT);
    button.setMaxWidth(Double.MAX_VALUE);
    button.setPrefHeight(42);

    button.setOnAction(event -> onNavigate.accept(page));

    button
        .hoverProperty()
        .addListener((observable, oldValue, hovered) -> updateButtonStyle(page, button));

    navigationButtons.put(page, button);
    getChildren().add(button);
  }

  public void setActivePage(String page) {
    activePage = page;
    refreshNavigationStyles();
  }

  private void refreshNavigationStyles() {
    navigationButtons.forEach(this::updateButtonStyle);
  }

  private void updateButtonStyle(String page, Button button) {
    boolean active = page.equals(activePage);

    String background =
        active ? Theme.PRIMARY : button.isHover() ? Theme.SIDEBAR_HOVER : "transparent";

    String textColor = active ? "white" : Theme.TEXT_LIGHT;

    button.setStyle(
        """
        -fx-background-color: %s;
        -fx-text-fill: %s;
        -fx-background-radius: 6px;
        -fx-font-size: 13px;
        -fx-font-weight: %s;
        -fx-padding: 10px 14px;
        -fx-cursor: hand;
        """
            .formatted(background, textColor, active ? "bold" : "normal"));
  }

  private VBox createAccountSection(Role role, Runnable onSignOut) {
    var roleLabel =
        new Label(
            switch (role) {
              case HR_ADMIN -> "HR Administrator";
              case EMPLOYEE -> "General Employee";
            });

    roleLabel.setStyle(
        """
        -fx-font-weight: bold;
        -fx-text-fill: white;
        -fx-font-size: 13px;
        """);

    var signOut = new Button("Sign out");

    signOut.setMaxWidth(Double.MAX_VALUE);
    signOut.setPrefHeight(38);

    signOut.setStyle(
        """
        -fx-background-color: %s;
        -fx-text-fill: %s;
        -fx-background-radius: 6px;
        -fx-cursor: hand;
        """
            .formatted(Theme.SIDEBAR_HOVER, Theme.TEXT_LIGHT));

    signOut.setOnAction(event -> onSignOut.run());

    var account = new VBox(12, roleLabel, signOut);
    account.setPadding(new Insets(8));

    return account;
  }
}
