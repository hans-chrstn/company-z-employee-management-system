package com.companyz.ems.ui.component;

import com.companyz.ems.ui.theme.Theme;
import java.util.Objects;
import javafx.scene.control.Button;

public final class ActionButton extends Button {

  public enum Variant {
    PRIMARY,
    SECONDARY,
    DANGER
  }

  private record Appearance(String background, String foreground, String border) {}

  private final Variant variant;

  public ActionButton(String text, Variant variant, Runnable onAction) {
    super(Objects.requireNonNull(text));

    this.variant = Objects.requireNonNull(variant);

    Objects.requireNonNull(onAction);

    setMinHeight(Theme.CONTROL_HEIGHT);
    setMaxWidth(Double.MAX_VALUE);

    setWrapText(true);
    setFocusTraversable(true);

    setOnAction(event -> onAction.run());

    hoverProperty().addListener((observable, previous, current) -> updateStyle());

    pressedProperty().addListener((observable, previous, current) -> updateStyle());

    focusedProperty().addListener((observable, previous, current) -> updateStyle());

    disabledProperty().addListener((observable, previous, current) -> updateStyle());

    updateStyle();
  }

  private Appearance resolveAppearance() {
    if (isDisabled()) {
      return new Appearance(Theme.SURFACE_MUTED, Theme.TEXT_DISABLED, Theme.BORDER);
    }

    return switch (variant) {
      case PRIMARY -> resolvePrimary();
      case SECONDARY -> resolveSecondary();
      case DANGER -> resolveDanger();
    };
  }

  private Appearance resolvePrimary() {
    var background =
        isPressed() ? Theme.PRIMARY_PRESSED : isHover() ? Theme.PRIMARY_HOVER : Theme.PRIMARY;

    return new Appearance(background, Theme.TEXT_ON_PRIMARY, background);
  }

  private Appearance resolveSecondary() {
    var background =
        isPressed() ? Theme.SURFACE_PRESSED : isHover() ? Theme.SURFACE_HOVER : Theme.SURFACE;

    return new Appearance(background, Theme.TEXT_PRIMARY, Theme.BORDER_STRONG);
  }

  private Appearance resolveDanger() {
    var background =
        isPressed() ? Theme.ERROR_PRESSED : isHover() ? Theme.ERROR_SUBTLE : Theme.SURFACE;

    return new Appearance(background, Theme.ERROR, Theme.ERROR_BORDER);
  }

  private void updateStyle() {
    var appearance = resolveAppearance();

    var border = isFocused() && !isDisabled() ? Theme.FOCUS : appearance.border();

    var cursor = isDisabled() ? "default" : "hand";

    setStyle(
        """
        -fx-background-color: %s;
        -fx-text-fill: %s;

        -fx-background-radius: %dpx;
        -fx-background-insets: 0;

        -fx-border-color: %s;
        -fx-border-radius: %dpx;
        -fx-border-width: 2px;

        -fx-font-size: %dpx;
        -fx-font-weight: bold;

        -fx-padding: %dpx %dpx;
        -fx-opacity: 1;
        -fx-cursor: %s;
        """
            .formatted(
                appearance.background(),
                appearance.foreground(),
                Theme.RADIUS_MEDIUM,
                border,
                Theme.RADIUS_MEDIUM,
                Theme.FONT_LABEL,
                Theme.SPACE_2,
                Theme.SPACE_4,
                cursor));
  }
}
