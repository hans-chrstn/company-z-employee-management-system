package com.companyz.ems.ui.layout;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public final class AppShell extends BorderPane {

  private final StackPane content = new StackPane();

  public AppShell() {
    setTop(createHeader());
    setLeft(createSidebar());
    setCenter(content);

    showPage("Dashboard");
  }

  private HBox createHeader() {
    var header = new HBox(new Label("Company Z - Employee Management System"));

    header.setPadding(new Insets(16));

    return header;
  }

  private VBox createSidebar() {
    var sidebar = new VBox(10);

    sidebar.setPadding(new Insets(16));
    sidebar.setPrefWidth(220);

    sidebar
        .getChildren()
        .addAll(
            createNavigationButton("Dashboard"),
            createNavigationButton("Employees"),
            createNavigationButton("Add Employee"),
            createNavigationButton("Salary Management"),
            createNavigationButton("Reports"));

    return sidebar;
  }

  private Button createNavigationButton(String name) {
    var button = new Button(name);

    button.setMaxWidth(Double.MAX_VALUE);
    button.setOnAction(event -> showPage(name));

    return button;
  }

  private void showPage(String name) {
    content.getChildren().setAll(new Label(name));
  }
}
