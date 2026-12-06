package com.companyz.ems.ui.component;

import com.companyz.ems.ui.theme.Theme;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public final class PageHeader extends VBox {

  public PageHeader(String title, String description) {
    setSpacing(6);

    var titleLabel = new Label(title);

    titleLabel.setStyle(
        """
        -fx-font-size: 28px;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_PRIMARY));

    var descriptionLabel = new Label(description);

    descriptionLabel.setWrapText(true);

    descriptionLabel.setStyle(
        """
        -fx-font-size: 14px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    getChildren().addAll(titleLabel, descriptionLabel);
  }
}
