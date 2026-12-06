package com.companyz.ems.ui.layout;

import com.companyz.ems.security.Role;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.navigation.Route;
import com.companyz.ems.ui.theme.Theme;
import com.companyz.ems.ui.view.DashboardView;
import java.util.Objects;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

public final class AppShell extends BorderPane {

  private final StackPane content = new StackPane();

  private final Role role;
  private final Header header;
  private final Sidebar sidebar;

  public AppShell(Role role, Runnable onSignOut) {
    this.role = Objects.requireNonNull(role);

    Objects.requireNonNull(onSignOut);

    header = new Header(role);

    sidebar = new Sidebar(role, this::showPage, onSignOut);

    content.setPadding(new Insets(24));

    content.setStyle(
        """
        -fx-background-color: %s;
        """
            .formatted(Theme.BACKGROUND));

    var scrollPane = new ScrollPane(content);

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
  }

  private Node createView(Route route) {
    return switch (route) {
      case DASHBOARD -> new DashboardView(role, this::showPage);

      case EMPLOYEES,
          ADD_EMPLOYEE,
          SALARY_MANAGEMENT,
          REPORTS,
          PERSONAL_INFORMATION,
          PAY_HISTORY,
          NEW_HIRES ->
          new PageHeader(route.getTitle(), "This page is under development.");
    };
  }
}
