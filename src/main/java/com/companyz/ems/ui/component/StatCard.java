package com.companyz.ems.ui.component;

import com.companyz.ems.ui.theme.Theme;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public final class StatCard extends VBox {

  private final Label valueLabel;

  public StatCard(String title, String value, String description) {
    setSpacing(10);
    setPadding(new Insets(20));
    setMinWidth(130);
    setMaxWidth(Double.MAX_VALUE);

    setStyle(
        """
        -fx-background-color: %s;
        -fx-background-radius: 8px;
        -fx-border-color: %s;
        -fx-border-radius: 8px;
        """
            .formatted(Theme.SURFACE, Theme.BORDER));

    var titleLabel = new Label(title);

    titleLabel.setWrapText(true);

    titleLabel.setStyle(
        """
        -fx-font-size: 13px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    valueLabel = new Label(value);

    valueLabel.setStyle(
        """
        -fx-font-size: 32px;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_PRIMARY));

    var descriptionLabel = new Label(description);

    descriptionLabel.setWrapText(true);

    descriptionLabel.setStyle(
        """
        -fx-font-size: 12px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    getChildren().addAll(titleLabel, valueLabel, descriptionLabel);
  }

  public void setValue(String value) {
    valueLabel.setText(value);
  }
}
