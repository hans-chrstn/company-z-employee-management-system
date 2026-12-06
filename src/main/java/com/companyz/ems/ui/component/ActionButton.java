package com.companyz.ems.ui.component;

import com.companyz.ems.ui.animation.Motion;
import com.companyz.ems.ui.theme.Theme;
import java.util.Locale;
import java.util.Objects;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.Button;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public final class ActionButton extends Button {

  public enum Variant {
    PRIMARY,
    SECONDARY,
    DANGER
  }

  private final Variant variant;

  private final ObjectProperty<Color> backgroundColor = new SimpleObjectProperty<>();

  private Timeline colorAnimation;

  public ActionButton(String text, Variant variant, Runnable onAction) {
    super(Objects.requireNonNull(text));

    this.variant = Objects.requireNonNull(variant);

    Objects.requireNonNull(onAction);

    getStyleClass().add("action-button");

    getStyleClass()
        .add(
            switch (variant) {
              case PRIMARY -> "action-primary";
              case SECONDARY -> "action-secondary";
              case DANGER -> "action-danger";
            });

    setMinHeight(Theme.CONTROL_HEIGHT);
    setMaxWidth(Double.MAX_VALUE);

    setWrapText(true);
    setFocusTraversable(true);
    setMnemonicParsing(false);

    setOnAction(event -> onAction.run());

    backgroundColor.addListener((observable, previous, current) -> {
      if (current != null) {
        applyBackground(current);
      }
    });

    hoverProperty().addListener((observable, previous, current) -> updateAppearance(true));

    pressedProperty().addListener((observable, previous, current) -> updateAppearance(true));

    armedProperty().addListener((observable, previous, current) -> updateAppearance(true));

    disabledProperty().addListener((observable, previous, current) -> updateAppearance(false));

    sceneProperty()
        .addListener((observable, previous, current) -> {
          if (current == null) {
            updateAppearance(false);
          }
        });

    updateAppearance(false);
  }

  private Color resolveBackground() {
    if (isDisabled()) {
      return Color.web(Theme.SURFACE_MUTED);
    }

    boolean pressed = isPressed() || isArmed();

    String color =
        switch (variant) {
          case PRIMARY ->
              pressed ? Theme.PRIMARY_PRESSED : isHover() ? Theme.PRIMARY_HOVER : Theme.PRIMARY;

          case SECONDARY ->
              pressed ? Theme.SURFACE_PRESSED : isHover() ? Theme.SURFACE_HOVER : Theme.SURFACE;

          case DANGER ->
              pressed ? Theme.ERROR_PRESSED : isHover() ? Theme.ERROR_SUBTLE : Theme.SURFACE;
        };

    return Color.web(color);
  }

  private void updateAppearance(boolean animated) {
    Color target = resolveBackground();

    Color current = backgroundColor.get();

    Motion.stop(colorAnimation);

    colorAnimation = null;

    if (current == null || !animated || Motion.isReducedMotion() || getScene() == null) {
      backgroundColor.set(target);
      return;
    }

    backgroundColor.set(current);

    if (current.equals(target)) {
      return;
    }

    Duration duration = isPressed() || isArmed() ? Motion.PRESS : Motion.HOVER;

    colorAnimation =
        new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(backgroundColor, current)),
            new KeyFrame(duration, new KeyValue(backgroundColor, target, Motion.EASE_OUT)));

    colorAnimation.play();
  }

  private void applyBackground(Color color) {
    String hex =
        String.format(
            Locale.ROOT,
            "#%02x%02x%02x",
            (int) Math.round(color.getRed() * 255),
            (int) Math.round(color.getGreen() * 255),
            (int) Math.round(color.getBlue() * 255));

    setStyle("-fx-background-color: " + hex + ";");
  }
}
