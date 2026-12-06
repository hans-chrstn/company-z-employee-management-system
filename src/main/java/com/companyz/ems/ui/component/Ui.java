package com.companyz.ems.ui.component;

import com.companyz.ems.ui.theme.Styles;
import com.companyz.ems.ui.theme.Theme;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Region;

public final class Ui {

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

  public static <T> void configureTable(TableView<T> table, String emptyMessage) {

    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

    table.setFixedCellSize(Theme.TABLE_ROW_HEIGHT);

    table.setPrefHeight(360);
    table.setMinHeight(200);

    table.setPlaceholder(body(emptyMessage));

    table.setFocusTraversable(true);
  }

  public static void configureDialog(DialogPane pane) {

    if (!pane.getStylesheets().contains(Styles.stylesheet())) {
      pane.getStylesheets().add(Styles.stylesheet());
    }

    pane.setPadding(new Insets(Theme.SPACE_5));

    pane.setStyle(
        """
        -fx-background-color: %s;
        -fx-font-size: %dpx;
        """
            .formatted(Theme.SURFACE, Theme.FONT_BODY));
  }
}
