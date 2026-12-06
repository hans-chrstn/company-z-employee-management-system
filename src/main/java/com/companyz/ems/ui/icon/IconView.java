package com.companyz.ems.ui.icon;

import com.companyz.ems.ui.theme.Theme;
import java.util.Objects;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.transform.Scale;

public final class IconView extends Pane {

  private static final double VIEWBOX_SIZE = 24.0;

  private final SVGPath path = new SVGPath();

  public IconView(Icon icon, String color) {
    this(icon, Theme.ICON_SIZE, color);
  }

  public IconView(Icon icon, double size, String color) {
    Objects.requireNonNull(icon);

    if (!Double.isFinite(size) || size <= 0) {
      throw new IllegalArgumentException("Icon size must be positive.");
    }

    path.setContent(icon.path());

    path.setFill(Color.TRANSPARENT);
    path.setStrokeWidth(1.75);

    path.setStrokeLineCap(StrokeLineCap.ROUND);

    path.setStrokeLineJoin(StrokeLineJoin.ROUND);

    setColor(color);

    var vector = new Group(path);

    double scale = size / VIEWBOX_SIZE;

    vector.getTransforms().add(new Scale(scale, scale, 0, 0));

    vector.setManaged(false);

    getChildren().add(vector);

    setMinSize(size, size);
    setPrefSize(size, size);
    setMaxSize(size, size);

    setMouseTransparent(true);
    setFocusTraversable(false);
  }

  public void setColor(String color) {
    path.setStroke(Color.web(Objects.requireNonNull(color)));
  }

  public void setIcon(Icon icon) {
    path.setContent(Objects.requireNonNull(icon).path());
  }
}
