package com.companyz.ems.ui.layout;

import com.companyz.ems.ui.component.Ui;
import com.companyz.ems.ui.icon.Icon;
import com.companyz.ems.ui.icon.IconView;
import com.companyz.ems.ui.navigation.Route;
import com.companyz.ems.ui.theme.Theme;
import java.util.Objects;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

public final class Header extends HBox {

  private static final double HEADER_HEIGHT = 64;

  private final Label pageTitle =
      Ui.label(Route.DASHBOARD.getTitle(), Theme.FONT_LABEL, Theme.TEXT_PRIMARY, true);

  public Header() {
    configureLayout();

    getChildren().add(createBreadcrumb());
  }

  private void configureLayout() {
    setAlignment(Pos.CENTER_LEFT);

    setSpacing(Theme.SPACE_4);

    setMinHeight(HEADER_HEIGHT);

    setPrefHeight(HEADER_HEIGHT);

    setPadding(new Insets(0, Theme.SPACE_8, 0, Theme.SPACE_8));

    setStyle(
        """
        -fx-background-color: %s;
        -fx-border-color: transparent transparent
            %s transparent;
        -fx-border-width: 0 0 1px 0;
        """
            .formatted(Theme.SURFACE, Theme.BORDER));
  }

  private HBox createBreadcrumb() {
    var workspace = Ui.label("Workspace", Theme.FONT_LABEL, Theme.TEXT_SECONDARY, false);

    var separator = new IconView(Icon.CHEVRON_RIGHT, 14, Theme.TEXT_MUTED);

    var breadcrumb = new HBox(Theme.SPACE_2, workspace, separator, pageTitle);

    breadcrumb.setAlignment(Pos.CENTER_LEFT);

    return breadcrumb;
  }

  public void setPageTitle(Route route) {
    pageTitle.setText(Objects.requireNonNull(route).getTitle());
  }
}
