package com.companyz.ems.ui.animation;

import java.util.Objects;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.util.Duration;

public final class Motion {

  public static final Duration PRESS = Duration.millis(90);

  public static final Duration HOVER = Duration.millis(130);

  public static final Duration NAVIGATION = Duration.millis(190);

  public static final Duration ENTER = Duration.millis(220);

  public static final Duration EXIT = Duration.millis(170);

  public static final Interpolator EASE_OUT =
      Interpolator.SPLINE(
          0.20, 0.80,
          0.20, 1.00);

  public static final Interpolator EASE_IN_OUT =
      Interpolator.SPLINE(
          0.40, 0.00,
          0.20, 1.00);

  private static boolean reducedMotion = Boolean.getBoolean("companyz.reduceMotion");

  private Motion() {}

  public static boolean isReducedMotion() {
    return reducedMotion;
  }

  public static void setReducedMotion(boolean enabled) {
    reducedMotion = enabled;
  }

  public static Timeline translateY(
      Node node, double target, Duration duration, Timeline previous) {
    Objects.requireNonNull(node);
    Objects.requireNonNull(duration);

    double current = node.getTranslateY();

    stop(previous);

    node.setTranslateY(current);

    if (reducedMotion
        || duration.lessThanOrEqualTo(Duration.ZERO)
        || Math.abs(current - target) < 0.1) {
      node.setTranslateY(target);

      return null;
    }

    var animation =
        new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(node.translateYProperty(), current)),
            new KeyFrame(duration, new KeyValue(node.translateYProperty(), target, EASE_OUT)));

    animation.play();

    return animation;
  }

  public static void stop(Timeline animation) {
    if (animation != null) {
      animation.stop();
    }
  }
}
