package com.companyz.ems.ui.component;

import com.companyz.ems.ui.animation.Motion;
import com.companyz.ems.ui.theme.Styles;
import com.companyz.ems.ui.theme.Theme;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Function;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.stage.WindowEvent;
import javafx.util.Duration;

public final class Ui {

  private static final Object DIALOG_MOTION_KEY = new Object();

  private Ui() {}

  public static Label label(String text, int size, String color, boolean bold) {

    var label = new Label(text);

    label.setWrapText(true);

    label.setStyle(
        """
        -fx-font-size: %dpx;
        -fx-text-fill: %s;
        -fx-font-weight: %s;
        """
            .formatted(size, color, bold ? "bold" : "normal"));

    return label;
  }

  public static Label sectionTitle(String text) {
    return label(text, Theme.FONT_SECTION_TITLE, Theme.TEXT_PRIMARY, true);
  }

  public static Label body(String text) {
    return label(text, Theme.FONT_BODY, Theme.TEXT_SECONDARY, false);
  }

  public static Label caption(String text) {
    return label(text, Theme.FONT_CAPTION, Theme.TEXT_SECONDARY, false);
  }

  public static Region divider() {
    var divider = new Region();

    divider.setMinHeight(1);
    divider.setPrefHeight(1);
    divider.setMaxHeight(1);

    divider.setStyle("-fx-background-color: " + Theme.BORDER + ";");

    return divider;
  }

  public static String money(BigDecimal amount) {
    return NumberFormat.getCurrencyInstance(Locale.US).format(amount);
  }

  public static <R, T> TableColumn<R, T> column(String title, Function<R, T> value, double width) {

    var column = new TableColumn<R, T>(title);

    column.setPrefWidth(width);

    column.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(value.apply(data.getValue())));

    return column;
  }

  public static <R> TableColumn<R, BigDecimal> moneyColumn(
      String title, Function<R, BigDecimal> value, double width) {

    var column = Ui.column(title, value, width);

    column.setCellFactory(ignored ->
        new TableCell<R, BigDecimal>() {

          {
            setStyle("-fx-alignment: center-right;");
          }

          @Override
          protected void updateItem(BigDecimal amount, boolean empty) {

            super.updateItem(amount, empty);

            setText(empty || amount == null ? null : Ui.money(amount));
          }
        });

    return column;
  }

  public static <T> void configureTable(TableView<T> table, String emptyMessage) {

    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

    table.setFixedCellSize(Theme.TABLE_ROW_HEIGHT);

    table.setPrefHeight(360);
    table.setMinHeight(200);

    table.setPlaceholder(body(emptyMessage));

    table.setFocusTraversable(true);
  }

  public static <T> void fitTable(TableView<T> table, int minimumRows, int maximumRows) {

    if (minimumRows < 1 || maximumRows < minimumRows) {

      throw new IllegalArgumentException("Invalid table row limits.");
    }

    int visibleRows = Math.max(minimumRows, Math.min(maximumRows, table.getItems().size()));

    double height = 44.0 + visibleRows * Theme.TABLE_ROW_HEIGHT;

    table.setMinHeight(height);
    table.setPrefHeight(height);
  }

  public static GridPane detailGrid() {
    var grid = new GridPane();

    grid.setHgap(Theme.SPACE_6);
    grid.setVgap(Theme.SPACE_5);

    for (int index = 0; index < 2; index++) {
      var column = new ColumnConstraints();

      column.setPercentWidth(50);
      column.setHgrow(Priority.ALWAYS);

      grid.getColumnConstraints().add(column);
    }

    return grid;
  }

  public static void addDetail(GridPane grid, String title, String value, int column, int row) {

    var detail =
        new VBox(
            Theme.SPACE_1, caption(title), label(value, Theme.FONT_BODY, Theme.TEXT_PRIMARY, true));

    grid.add(detail, column, row);
  }

  public static void configureDialog(DialogPane pane) {

    if (!pane.getStylesheets().contains(Styles.stylesheet())) {

      pane.getStylesheets().add(Styles.stylesheet());
    }

    pane.setPadding(new Insets(Theme.SPACE_5));

    pane.setStyle(
        """
        -fx-background-color: %s;
        -fx-background-insets: 0;
        -fx-font-size: %dpx;
        """
            .formatted(Theme.SURFACE, Theme.FONT_BODY));

    if (!pane.getProperties().containsKey(DIALOG_MOTION_KEY)) {

      pane.getProperties().put(DIALOG_MOTION_KEY, new DialogMotion(pane));
    }
  }

  private static final class DialogMotion {

    private static final double OFFSET = 4;

    private final DialogPane pane;

    private Scene scene;
    private Window window;

    private Timeline animation;

    private Node animatedContent;

    private double originalOpacity;
    private double originalOffset;

    private final ChangeListener<Window> windowListener =
        (observable, previous, current) -> observeWindow(current);

    private final EventHandler<WindowEvent> shownHandler = event -> animateContent();

    private final EventHandler<WindowEvent> hiddenHandler = event -> restoreContent();

    private DialogMotion(DialogPane pane) {
      this.pane = pane;

      pane.sceneProperty().addListener((observable, previous, current) -> observeScene(current));

      observeScene(pane.getScene());
    }

    private void observeScene(Scene current) {
      if (scene == current) {
        return;
      }

      if (scene != null) {
        scene.windowProperty().removeListener(windowListener);
      }

      scene = current;

      if (scene == null) {
        observeWindow(null);
        return;
      }

      scene.windowProperty().addListener(windowListener);

      observeWindow(scene.getWindow());
    }

    private void observeWindow(Window current) {
      if (window == current) {
        return;
      }

      if (window != null) {
        window.removeEventHandler(WindowEvent.WINDOW_SHOWN, shownHandler);

        window.removeEventHandler(WindowEvent.WINDOW_HIDDEN, hiddenHandler);
      }

      restoreContent();

      window = current;

      if (window == null) {
        return;
      }

      window.addEventHandler(WindowEvent.WINDOW_SHOWN, shownHandler);

      window.addEventHandler(WindowEvent.WINDOW_HIDDEN, hiddenHandler);

      if (window.isShowing()) {
        animateContent();
      }
    }

    private void animateContent() {
      restoreContent();

      if (Motion.isReducedMotion()) {
        return;
      }

      var content = pane.getContent();

      if (content == null) {
        return;
      }

      animatedContent = content;

      originalOpacity = content.getOpacity();
      originalOffset = content.getTranslateY();

      double startOpacity = originalOpacity * 0.85;

      double startOffset = originalOffset + OFFSET;

      content.setOpacity(startOpacity);
      content.setTranslateY(startOffset);

      animation =
          new Timeline(
              new KeyFrame(
                  Duration.ZERO,
                  new KeyValue(content.opacityProperty(), startOpacity),
                  new KeyValue(content.translateYProperty(), startOffset)),
              new KeyFrame(
                  Motion.ENTER,
                  new KeyValue(content.opacityProperty(), originalOpacity, Motion.EASE_OUT),
                  new KeyValue(content.translateYProperty(), originalOffset, Motion.EASE_OUT)));

      animation.setOnFinished(event -> restoreContent());

      animation.play();
    }

    private void restoreContent() {
      Motion.stop(animation);
      animation = null;

      if (animatedContent != null) {
        animatedContent.setOpacity(originalOpacity);

        animatedContent.setTranslateY(originalOffset);

        animatedContent = null;
      }
    }
  }
}
