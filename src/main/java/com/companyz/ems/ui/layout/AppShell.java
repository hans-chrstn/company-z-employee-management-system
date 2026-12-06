package com.companyz.ems.ui.layout;

import com.companyz.ems.security.Role;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.mock.DemoEmployees;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.navigation.Route;
import com.companyz.ems.ui.theme.Theme;
import com.companyz.ems.ui.view.DashboardView;
import com.companyz.ems.ui.view.EmployeeListView;
import java.util.Objects;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

public final class AppShell extends BorderPane {

  private final StackPane content = new StackPane();

  private final ScrollPane scrollPane = new ScrollPane(content);

  private final ObservableList<EmployeeRow> employees;

  private final Role role;
  private final Header header;
  private final Sidebar sidebar;

  public AppShell(Role role, Runnable onSignOut) {
    this.role = Objects.requireNonNull(role);

    Objects.requireNonNull(onSignOut);

    employees =
        role == Role.HR_ADMIN
            ? FXCollections.observableArrayList(DemoEmployees.create())
            : FXCollections.observableArrayList();

    header = new Header(role);

    sidebar = new Sidebar(role, this::showPage, onSignOut);

    content.setPadding(new Insets(24));
    content.setAlignment(Pos.TOP_LEFT);

    content.setStyle(
        """
        -fx-background-color: %s;
        """
            .formatted(Theme.BACKGROUND));

    scrollPane.setFitToWidth(true);
    scrollPane.setFitToHeight(true);

    scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

    scrollPane.setStyle(
        """
        -fx-background-color: transparent;
        -fx-background: %s;
        -fx-padding: 0;
        """
            .formatted(Theme.BACKGROUND));

    var workspace = new BorderPane();

    workspace.setTop(header);
    workspace.setCenter(scrollPane);

    setLeft(sidebar);
    setCenter(workspace);

    showPage(Route.DASHBOARD);
  }

  private void showPage(Route route) {
    Objects.requireNonNull(route);

    if (!route.isAccessibleBy(role)) {
      throw new IllegalArgumentException("Route is not accessible: " + route);
    }

    var view = createView(route);

    header.setPageTitle(route);
    sidebar.setActivePage(route);

    content.getChildren().setAll(view);

    scrollPane.setVvalue(0);
    scrollPane.setHvalue(0);
  }

  private Node createView(Route route) {
    return switch (route) {
      case DASHBOARD -> new DashboardView(role, this::showPage);

      case EMPLOYEES -> new EmployeeListView(employees, this::showPage);

      case ADD_EMPLOYEE, SALARY_MANAGEMENT, REPORTS, PERSONAL_INFORMATION, PAY_HISTORY, NEW_HIRES ->
          new PageHeader(route.getTitle(), "This page is under development.");
    };
  }
}
