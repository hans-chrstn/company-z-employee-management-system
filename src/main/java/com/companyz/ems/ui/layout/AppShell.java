package com.companyz.ems.ui.layout;

import com.companyz.ems.security.Role;
import java.util.Objects;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public final class AppShell extends BorderPane {

  private final StackPane content = new StackPane();

  private final Role role;
  private final Runnable onSignOut;

  public AppShell(Role role, Runnable onSignOut) {
    this.role = Objects.requireNonNull(role);
    this.onSignOut = Objects.requireNonNull(onSignOut);

    setTop(createHeader());
    setLeft(createSidebar());
    setCenter(content);

    showPage("Dashboard");
  }

  private HBox createHeader() {
    var title = new Label("Company Z - Employee Management System");

    var spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    var roleLabel = new Label(getRoleName());

    var header = new HBox(16, title, spacer, roleLabel);
    header.setPadding(new Insets(16));

    return header;
  }

  private VBox createSidebar() {
    var sidebar = new VBox(10);

    sidebar.setPadding(new Insets(16));
    sidebar.setPrefWidth(220);

    sidebar.getChildren().add(createNavigationButton("Dashboard"));

    switch (role) {
      case HR_ADMIN ->
          sidebar
              .getChildren()
              .addAll(
                  createNavigationButton("Employees"),
                  createNavigationButton("Add Employee"),
                  createNavigationButton("Salary Management"),
                  createNavigationButton("Reports"));

      case EMPLOYEE ->
          sidebar
              .getChildren()
              .addAll(
                  createNavigationButton("Personal Information"),
                  createNavigationButton("Pay History"),
                  createNavigationButton("New Hires"));
    }

    var spacer = new Region();
    VBox.setVgrow(spacer, Priority.ALWAYS);

    var signOut = new Button("Sign out");

    signOut.setMaxWidth(Double.MAX_VALUE);
    signOut.setOnAction(event -> onSignOut.run());

    sidebar.getChildren().addAll(spacer, new Label(getRoleName()), signOut);

    return sidebar;
  }

  private Button createNavigationButton(String name) {
    var button = new Button(name);

    button.setMaxWidth(Double.MAX_VALUE);
    button.setOnAction(event -> showPage(name));

    return button;
  }

  private String getRoleName() {
    return switch (role) {
      case HR_ADMIN -> "HR Administrator";
      case EMPLOYEE -> "General Employee";
    };
  }

  private void showPage(String name) {
    content.getChildren().setAll(new Label(name));
  }
}
