package com.companyz.ems.ui.layout;

import com.companyz.ems.security.Role;
import com.companyz.ems.ui.theme.Theme;
import java.util.Objects;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

public final class AppShell extends BorderPane {

  private final StackPane content = new StackPane();

  private final Header header;
  private final Sidebar sidebar;

  public AppShell(Role role, Runnable onSignOut) {
    Objects.requireNonNull(role);
    Objects.requireNonNull(onSignOut);

    header = new Header(role);

    sidebar = new Sidebar(role, this::showPage, onSignOut);

    content.setPadding(new Insets(24));
    content.setAlignment(Pos.TOP_LEFT);

    content.setStyle("-fx-background-color: " + Theme.BACKGROUND + ";");

    var workspace = new BorderPane();

    workspace.setTop(header);
    workspace.setCenter(content);

    setLeft(sidebar);
    setCenter(workspace);

    showPage("Dashboard");
  }

  private void showPage(String name) {
    header.setPageTitle(name);
    sidebar.setActivePage(name);

    var placeholder = new Label(name);

    placeholder.setStyle(
        """
        -fx-font-size: 28px;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_PRIMARY));

    content.getChildren().setAll(placeholder);
  }
}
