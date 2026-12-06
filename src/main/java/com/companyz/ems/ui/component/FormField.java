package com.companyz.ems.ui.component;

import com.companyz.ems.ui.theme.Theme;
import java.util.Objects;
import javafx.css.PseudoClass;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public final class FormField extends VBox {

  private static final PseudoClass INVALID = PseudoClass.getPseudoClass("invalid");

  private final Control control;
  private final Label label;
  private final Label error;

  public FormField(String title, Control control) {
    this.control = Objects.requireNonNull(control);

    label = Ui.label(title, Theme.FONT_LABEL, Theme.TEXT_PRIMARY, true);

    error = Ui.label("", Theme.FONT_CAPTION, Theme.ERROR, false);

    setSpacing(Theme.SPACE_2);
    setFillWidth(true);
    setMinWidth(0);
    setMaxWidth(Double.MAX_VALUE);

    control.setMinHeight(Theme.CONTROL_HEIGHT);
    control.setPrefHeight(Theme.CONTROL_HEIGHT);
    control.setMaxWidth(Double.MAX_VALUE);

    error.setMaxWidth(Double.MAX_VALUE);

    setTitle(title);
    clearError();

    getChildren().addAll(label, control, error);
  }

  public void setTitle(String title) {
    label.setText(Objects.requireNonNull(title));
    label.setLabelFor(control);
    control.setAccessibleText(title);
  }

  public void setError(String message) {
    Objects.requireNonNull(message);

    error.setText(message);
    error.setManaged(true);
    error.setVisible(true);

    control.pseudoClassStateChanged(INVALID, true);
    control.setAccessibleHelp(message);
  }

  public void clearError() {
    error.setText("");
    error.setManaged(false);
    error.setVisible(false);

    control.pseudoClassStateChanged(INVALID, false);
    control.setAccessibleHelp("");
  }
}
