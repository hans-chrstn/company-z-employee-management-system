package com.companyz.ems.ui.layout;

import com.companyz.ems.security.Role;
import com.companyz.ems.ui.navigation.Route;
import com.companyz.ems.ui.theme.Theme;
import java.util.EnumMap;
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

  private final Map<Route, Button> navigationButtons = new EnumMap<>(Route.class);

  private final Consumer<Route> onNavigate;

  private Route activePage = Route.DASHBOARD;

  public Sidebar(Role role, Consumer<Route> onNavigate, Runnable onSignOut) {
    Objects.requireNonNull(role);
    Objects.requireNonNull(onSignOut);

    this.onNavigate = Objects.requireNonNull(onNavigate);

    setPrefWidth(240);
    setMinWidth(240);
    setMaxWidth(240);
    setSpacing(8);
    setPadding(new Insets(20, 12, 16, 12));

    setStyle(
        """
        -fx-background-color: %s;
        """
            .formatted(Theme.SIDEBAR));

    getChildren().addAll(createBranding(), new Separator(), createSectionLabel("WORKSPACE"));

    for (var route : Route.values()) {
      if (route.isAccessibleBy(role)) {
        addNavigationButton(route);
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

  private void addNavigationButton(Route route) {
    var button = new Button(route.getTitle());

    button.setAlignment(Pos.CENTER_LEFT);
    button.setMaxWidth(Double.MAX_VALUE);
    button.setPrefHeight(42);

    button.setOnAction(event -> onNavigate.accept(route));

    button
        .hoverProperty()
        .addListener((observable, oldValue, hovered) -> updateButtonStyle(route, button));

    navigationButtons.put(route, button);
    getChildren().add(button);
  }

  public void setActivePage(Route route) {
    activePage = Objects.requireNonNull(route);
    refreshNavigationStyles();
  }

  private void refreshNavigationStyles() {
    navigationButtons.forEach(this::updateButtonStyle);
  }

  private void updateButtonStyle(Route route, Button button) {
    boolean active = route == activePage;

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
