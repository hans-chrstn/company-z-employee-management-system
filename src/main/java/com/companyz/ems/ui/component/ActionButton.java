package com.companyz.ems.ui.component;

import com.companyz.ems.ui.theme.Theme;
import java.util.Objects;
import javafx.scene.control.Button;

public final class ActionButton extends Button {

  public enum Variant {
    PRIMARY,
    SECONDARY
  }

  private final Variant variant;

  public ActionButton(String text, Variant variant, Runnable onAction) {
    super(text);

    this.variant = Objects.requireNonNull(variant);

    Objects.requireNonNull(onAction);

    setMinHeight(42);
    setMaxWidth(Double.MAX_VALUE);
    setWrapText(true);

    setOnAction(event -> onAction.run());

    hoverProperty().addListener((observable, oldValue, hovered) -> updateStyle());

    updateStyle();
  }

  private void updateStyle() {
    String background;
    String foreground;

    switch (variant) {
      case PRIMARY -> {
        background = isHover() ? Theme.PRIMARY_HOVER : Theme.PRIMARY;

        foreground = "white";
      }

      case SECONDARY -> {
        background = isHover() ? "#dbeafe" : "#eff6ff";

        foreground = Theme.PRIMARY;
      }

      default -> throw new IllegalStateException("Unsupported button variant");
    }

    setStyle(
        """
        -fx-background-color: %s;
        -fx-text-fill: %s;
        -fx-font-size: 13px;
        -fx-font-weight: bold;
        -fx-background-radius: 6px;
        -fx-padding: 10px 18px;
        -fx-cursor: hand;
        """
            .formatted(background, foreground));
  }
}
