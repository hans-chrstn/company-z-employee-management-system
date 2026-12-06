package com.companyz.ems.ui.layout;

import com.companyz.ems.security.Role;
import com.companyz.ems.ui.navigation.Route;
import com.companyz.ems.ui.theme.Theme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

public final class Header extends HBox {

  private final Label pageTitle = new Label(Route.DASHBOARD.getTitle());

  public Header(Role role) {
    setAlignment(Pos.CENTER_LEFT);
    setPadding(new Insets(18, 24, 18, 24));
    setSpacing(16);

    setStyle(
        """
        -fx-background-color: %s;
        -fx-border-color: transparent transparent %s transparent;
        """
            .formatted(Theme.SURFACE, Theme.BORDER));

    pageTitle.setStyle(
        """
        -fx-font-size: 18px;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_PRIMARY));

    var spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    var roleLabel =
        new Label(
            switch (role) {
              case HR_ADMIN -> "HR Administrator";
              case EMPLOYEE -> "General Employee";
            });

    roleLabel.setStyle(
        """
        -fx-font-size: 13px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    getChildren().addAll(pageTitle, spacer, roleLabel);
  }

  public void setPageTitle(Route route) {
    pageTitle.setText(route.getTitle());
  }
}
