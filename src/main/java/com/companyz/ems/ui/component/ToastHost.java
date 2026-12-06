package com.companyz.ems.ui.component;

import com.companyz.ems.ui.animation.Motion;
import com.companyz.ems.ui.icon.Icon;
import com.companyz.ems.ui.icon.IconView;
import com.companyz.ems.ui.theme.Theme;
import java.util.Objects;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public final class ToastHost extends StackPane {

  private static final Duration DISPLAY_DURATION = Duration.seconds(4);

  private static final double OFFSET = 8;

  private final Label title = Ui.label("", Theme.FONT_BODY, Theme.TEXT_PRIMARY, true);

  private final Label description = Ui.caption("");

  private final HBox notification;

  private final PauseTransition displayTimer = new PauseTransition(DISPLAY_DURATION);

  private Timeline animation;

  public ToastHost() {
    notification = createNotification();

    setAlignment(Pos.BOTTOM_RIGHT);
    setPadding(new Insets(Theme.SPACE_6));

    setMinSize(0, 0);

    setPickOnBounds(false);
    setMouseTransparent(true);
    setFocusTraversable(false);

    getChildren().add(notification);

    setVisible(false);

    displayTimer.setOnFinished(event -> dismiss());

    sceneProperty()
        .addListener((observable, previous, current) -> {
          if (current == null) {
            clear();
          }
        });
  }

  private HBox createNotification() {
    var icon = new IconView(Icon.CHECK, 22, Theme.SUCCESS);

    var message = new VBox(Theme.SPACE_1, title, description);

    HBox.setHgrow(message, Priority.ALWAYS);

    var container = new HBox(Theme.SPACE_3, icon, message);

    container.setAlignment(Pos.CENTER_LEFT);

    container.setPadding(new Insets(Theme.SPACE_4));

    container.setMinWidth(0);
    container.setPrefWidth(320);
    container.setMaxWidth(360);

    container.setMaxHeight(USE_PREF_SIZE);

    container.setStyle(
        """
        -fx-background-color: %s;
        -fx-background-insets: 0;
        -fx-background-radius: %dpx;

        -fx-border-color: %s;
        -fx-border-width: 1px;
        -fx-border-radius: %dpx;
        """
            .formatted(Theme.SURFACE, Theme.RADIUS_LARGE, Theme.BORDER_STRONG, Theme.RADIUS_LARGE));

    return container;
  }

  public void showSuccess(String heading, String message) {

    Objects.requireNonNull(heading);
    Objects.requireNonNull(message);

    if (getScene() == null) {
      return;
    }

    clear();

    title.setText(heading);
    description.setText(message);

    boolean hasDescription = !message.isBlank();

    description.setManaged(hasDescription);
    description.setVisible(hasDescription);

    setAccessibleText(heading + ". " + message);

    setVisible(true);

    if (Motion.isReducedMotion()) {
      notification.setOpacity(1);
      notification.setTranslateY(0);

    } else {
      notification.setOpacity(0);
      notification.setTranslateY(OFFSET);

      animation =
          new Timeline(
              new KeyFrame(
                  Duration.ZERO,
                  new KeyValue(notification.opacityProperty(), 0.0),
                  new KeyValue(notification.translateYProperty(), OFFSET)),
              new KeyFrame(
                  Motion.ENTER,
                  new KeyValue(notification.opacityProperty(), 1.0, Motion.EASE_OUT),
                  new KeyValue(notification.translateYProperty(), 0.0, Motion.EASE_OUT)));

      animation.play();
    }

    displayTimer.playFromStart();
  }

  public void dismiss() {
    if (!isVisible()) {
      return;
    }

    displayTimer.stop();

    double currentOpacity = notification.getOpacity();

    double currentOffset = notification.getTranslateY();

    Motion.stop(animation);
    animation = null;

    if (Motion.isReducedMotion()) {
      clear();
      return;
    }

    animation =
        new Timeline(
            new KeyFrame(
                Duration.ZERO,
                new KeyValue(notification.opacityProperty(), currentOpacity),
                new KeyValue(notification.translateYProperty(), currentOffset)),
            new KeyFrame(
                Motion.EXIT,
                new KeyValue(notification.opacityProperty(), 0.0, Motion.EASE_IN_OUT),
                new KeyValue(notification.translateYProperty(), OFFSET, Motion.EASE_IN_OUT)));

    animation.setOnFinished(event -> clear());

    animation.play();
  }

  public void clear() {
    displayTimer.stop();

    Motion.stop(animation);
    animation = null;

    setVisible(false);

    notification.setOpacity(1);
    notification.setTranslateY(0);

    title.setText("");
    description.setText("");

    setAccessibleText("");
  }
}
