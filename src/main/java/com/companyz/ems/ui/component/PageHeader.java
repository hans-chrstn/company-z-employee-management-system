package com.companyz.ems.ui.component;

import com.companyz.ems.ui.theme.Theme;
import java.util.Objects;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public final class PageHeader extends VBox {

  public PageHeader(String title, String description) {
    Objects.requireNonNull(title);
    Objects.requireNonNull(description);

    setSpacing(Theme.SPACE_2);
    setFillWidth(true);
    setMaxWidth(Double.MAX_VALUE);

    var titleLabel = new Label(title);

    titleLabel.setWrapText(true);

    titleLabel.setStyle(
        """
        -fx-font-size: %dpx;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.FONT_PAGE_TITLE, Theme.TEXT_PRIMARY));

    getChildren().add(titleLabel);

    if (!description.isBlank()) {
      var descriptionLabel = new Label(description);

      descriptionLabel.setWrapText(true);

      descriptionLabel.setStyle(
          """
          -fx-font-size: %dpx;
          -fx-text-fill: %s;
          """
              .formatted(Theme.FONT_BODY, Theme.TEXT_SECONDARY));

      getChildren().add(descriptionLabel);
    }
  }

  public PageHeader(String title) {
    this(title, "");
  }
}
