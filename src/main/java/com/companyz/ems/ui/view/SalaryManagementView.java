package com.companyz.ems.ui.view;

import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.FormField;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.component.Ui;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.theme.Theme;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public final class SalaryManagementView extends VBox {

  private enum AdjustmentMode {
    RANGE("Within salary range"),
    BELOW_AMOUNT("Below specified amount");

    private final String title;

    AdjustmentMode(String title) {
      this.title = title;
    }

    @Override
    public String toString() {
      return title;
    }
  }

  private record SalaryAdjustment(EmployeeRow employee, BigDecimal newSalary) {

    public BigDecimal increase() {
      return newSalary.subtract(employee.salary());
    }
  }

  private final ObservableList<EmployeeRow> employees;

  private final ComboBox<AdjustmentMode> mode = new ComboBox<>();

  private final TextField minimumSalary = new TextField();
  private final TextField maximumSalary = new TextField();
  private final TextField percentage = new TextField();

  private final FormField minimumField = new FormField("Minimum salary ($)", minimumSalary);

  private final FormField maximumField = new FormField("Maximum salary ($)", maximumSalary);

  private final FormField percentageField = new FormField("Increase (%)", percentage);

  private final TableView<SalaryAdjustment> table = new TableView<>();

  private final Label explanation = Ui.caption("");
  private final Label affectedCount = Ui.caption("");
  private final Label feedback = Ui.body("");

  private final Label totalIncrease = Ui.label("$0.00", 28, Theme.TEXT_PRIMARY, true);

  private final ActionButton confirmButton =
      new ActionButton("Apply salary increase", ActionButton.Variant.PRIMARY, this::applyIncrease);

  private List<SalaryAdjustment> preview = List.of();
  private List<EmployeeRow> previewSnapshot = List.of();

  public SalaryManagementView(ObservableList<EmployeeRow> employees) {

    this.employees = Objects.requireNonNull(employees);

    setSpacing(Theme.SPACE_6);
    setFillWidth(true);

    configureInputs();
    configureTable();

    getChildren()
        .addAll(
            new PageHeader(
                "Salary management", "Review and apply percentage-based salary increases."),
            createAdjustmentSection(),
            Ui.divider(),
            createPreviewSection());

    configureListeners();

    updateAdjustmentMode();
    invalidatePreview();
  }

  private void configureInputs() {
    mode.getItems().setAll(AdjustmentMode.values());
    mode.setValue(AdjustmentMode.RANGE);

    mode.setMaxWidth(Double.MAX_VALUE);

    minimumSalary.setPromptText("40000.00");
    maximumSalary.setPromptText("60000.00");
    percentage.setPromptText("5");

    for (var field : List.of(minimumField, maximumField, percentageField)) {

      field.setMinWidth(0);
      field.setPrefWidth(0);

      HBox.setHgrow(field, Priority.ALWAYS);
    }

    feedback.setMinHeight(20);
    feedback.setMaxWidth(Double.MAX_VALUE);
  }

  private VBox createAdjustmentSection() {
    var modeField = new FormField("Adjustment type", mode);

    modeField.setMaxWidth(320);

    var fields = new HBox(Theme.SPACE_4, minimumField, maximumField, percentageField);

    fields.setAlignment(Pos.TOP_LEFT);

    var previewButton =
        new ActionButton(
            "Preview adjustment", ActionButton.Variant.SECONDARY, this::previewIncrease);

    var reset = new ActionButton("Reset", ActionButton.Variant.SECONDARY, this::reset);

    var spacer = new Region();

    HBox.setHgrow(spacer, Priority.ALWAYS);

    var actions = new HBox(Theme.SPACE_3, spacer, reset, previewButton);

    actions.setAlignment(Pos.CENTER_RIGHT);

    return new VBox(Theme.SPACE_4, modeField, fields, explanation, actions);
  }

  private VBox createPreviewSection() {
    var heading = Ui.sectionTitle("Adjustment preview");

    HBox.setHgrow(heading, Priority.ALWAYS);

    var header = new HBox(Theme.SPACE_4, heading, affectedCount);

    header.setAlignment(Pos.CENTER_LEFT);

    var summary =
        new VBox(Theme.SPACE_1, Ui.caption("Total annual salary increase"), totalIncrease);

    var spacer = new Region();

    HBox.setHgrow(spacer, Priority.ALWAYS);

    var actions = new HBox(Theme.SPACE_4, summary, spacer, confirmButton);

    actions.setAlignment(Pos.CENTER_LEFT);

    return new VBox(Theme.SPACE_4, header, table, actions, feedback);
  }

  private void configureTable() {
    table.getColumns().add(Ui.column("ID", row -> row.employee().id(), 65));

    table.getColumns().add(Ui.column("Employee", row -> row.employee().name(), 160));

    table.getColumns().add(moneyColumn("Current salary", row -> row.employee().salary()));

    table.getColumns().add(moneyColumn("Increase", SalaryAdjustment::increase));

    table.getColumns().add(moneyColumn("New salary", SalaryAdjustment::newSalary));

    Ui.configureTable(table, "Generate a preview to review salary changes.");

    table.setPrefHeight(280);
    table.setMinHeight(200);
  }

  private TableColumn<SalaryAdjustment, BigDecimal> moneyColumn(
      String title, Function<SalaryAdjustment, BigDecimal> value) {

    var column = Ui.column(title, value, 125);

    column.setCellFactory(ignored ->
        new TableCell<SalaryAdjustment, BigDecimal>() {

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

  private void configureListeners() {
    mode.valueProperty()
        .addListener((observable, previous, current) -> {
          updateAdjustmentMode();
          invalidatePreview();
        });

    for (var input : List.of(minimumSalary, maximumSalary, percentage)) {

      input.textProperty().addListener((observable, previous, current) -> invalidatePreview());

      input.setOnAction(event -> previewIncrease());
    }
  }

  private void updateAdjustmentMode() {
    boolean range = mode.getValue() == AdjustmentMode.RANGE;

    minimumField.setManaged(range);
    minimumField.setVisible(range);

    maximumField.setTitle(range ? "Maximum salary ($)" : "Salary threshold ($)");

    explanation.setText(
        range
            ? "Includes employees at both salary boundaries."
            : "Includes employees whose salaries are strictly below the threshold.");
  }

  private void previewIncrease() {
    invalidatePreview();

    try {
      boolean range = mode.getValue() == AdjustmentMode.RANGE;

      var maximum =
          parseAmount(maximumSalary, maximumField, range ? "Maximum salary" : "Salary threshold");

      if (maximum.signum() <= 0) {
        throw invalid(maximumField, maximumSalary, "Enter a positive salary amount.");
      }

      BigDecimal minimum = BigDecimal.ZERO;

      if (range) {
        minimum = parseAmount(minimumSalary, minimumField, "Minimum salary");

        if (minimum.signum() < 0) {
          throw invalid(minimumField, minimumSalary, "Minimum salary cannot be negative.");
        }

        if (minimum.compareTo(maximum) > 0) {
          throw invalid(
              minimumField, minimumSalary, "Minimum salary cannot exceed maximum salary.");
        }
      }

      var increasePercentage = parseAmount(percentage, percentageField, "Increase percentage");

      if (increasePercentage.signum() <= 0) {
        throw invalid(percentageField, percentage, "Increase percentage must be positive.");
      }

      var multiplier = BigDecimal.ONE.add(increasePercentage.movePointLeft(2));

      var adjustments = new ArrayList<SalaryAdjustment>();

      var snapshot = List.copyOf(employees);

      for (var employee : snapshot) {
        var currentSalary = employee.salary();

        boolean qualifies =
            range
                ? currentSalary.compareTo(minimum) >= 0 && currentSalary.compareTo(maximum) <= 0
                : currentSalary.compareTo(maximum) < 0;

        if (!qualifies) {
          continue;
        }

        var newSalary = currentSalary.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);

        if (newSalary.compareTo(currentSalary) > 0) {
          adjustments.add(new SalaryAdjustment(employee, newSalary));
        }
      }

      preview = List.copyOf(adjustments);
      previewSnapshot = snapshot;

      table.getItems().setAll(preview);

      updateSummary();

      confirmButton.setDisable(preview.isEmpty());

      if (preview.isEmpty()) {
        showFeedback("No employees qualify for this increase.", Theme.TEXT_SECONDARY);

      } else {
        showFeedback(
            "Review the affected employees before applying the increase.", Theme.TEXT_SECONDARY);
      }

    } catch (IllegalArgumentException exception) {
      showFeedback(exception.getMessage(), Theme.ERROR);
    }
  }

  private void applyIncrease() {
    if (preview.isEmpty()) {
      return;
    }

    if (!employees.equals(previewSnapshot)) {
      showStalePreview();
      return;
    }

    var pendingAdjustments = preview;
    var pendingSnapshot = previewSnapshot;

    var confirm = new ButtonType("Apply increase", ButtonBar.ButtonData.OK_DONE);

    var dialog = new Alert(Alert.AlertType.CONFIRMATION, "", confirm, ButtonType.CANCEL);

    dialog.initOwner(getScene().getWindow());

    dialog.setTitle("Confirm salary increase");
    dialog.setHeaderText(null);
    dialog.setGraphic(null);

    var pane = dialog.getDialogPane();

    Ui.configureDialog(pane);

    var content =
        new VBox(
            Theme.SPACE_3,
            Ui.sectionTitle("Apply salary increase?"),
            Ui.body(
                "%d employee salary record(s) will be updated."
                    .formatted(pendingAdjustments.size())),
            Ui.caption("Total annual salary increase"),
            Ui.label(Ui.money(calculateTotalIncrease()), 28, Theme.TEXT_PRIMARY, true),
            Ui.body("Historical payroll statements will remain unchanged."));

    pane.setContent(content);
    pane.setPrefWidth(460);

    var applyButton = (Button) pane.lookupButton(confirm);

    var cancelButton = (Button) pane.lookupButton(ButtonType.CANCEL);

    applyButton.getStyleClass().add("action-primary");

    applyButton.setDefaultButton(false);
    cancelButton.setDefaultButton(true);

    dialog.setOnShown(event -> cancelButton.requestFocus());

    var result = dialog.showAndWait();

    if (result.isEmpty() || result.get() != confirm) {
      return;
    }

    if (preview != pendingAdjustments || !employees.equals(pendingSnapshot)) {

      showStalePreview();
      return;
    }

    var replacements = new HashMap<Integer, EmployeeRow>();

    for (var adjustment : pendingAdjustments) {
      var employee = adjustment.employee();

      replacements.put(employee.id(), employee.withSalary(adjustment.newSalary()));
    }

    int updatedCount = pendingAdjustments.size();
    var increase = calculateTotalIncrease();

    var updatedEmployees =
        employees.stream()
            .map(employee -> replacements.getOrDefault(employee.id(), employee))
            .toList();

    employees.setAll(updatedEmployees);

    reset();

    showFeedback(
        "%d salary record(s) updated. Total annual increase: %s."
            .formatted(updatedCount, Ui.money(increase)),
        Theme.SUCCESS);
  }

  private void showStalePreview() {
    invalidatePreview();

    showFeedback("Employee records changed. Generate a new preview.", Theme.ERROR);
  }

  private BigDecimal parseAmount(TextField input, FormField field, String title) {

    var value = input.getText().strip();

    if (value.isEmpty()) {
      throw invalid(field, input, title + " is required.");
    }

    if (!value.matches("-?\\d{1,12}(\\.\\d{1,2})?")) {
      throw invalid(field, input, "Enter a number with up to two decimal places.");
    }

    return new BigDecimal(value);
  }

  private IllegalArgumentException invalid(FormField field, TextField input, String message) {

    field.setError(message);

    input.requestFocus();

    return new IllegalArgumentException(message);
  }

  private BigDecimal calculateTotalIncrease() {
    return preview.stream()
        .map(SalaryAdjustment::increase)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  private void updateSummary() {
    affectedCount.setText(preview.size() + " employee(s) affected");

    totalIncrease.setText(Ui.money(calculateTotalIncrease()));
  }

  private void invalidatePreview() {
    preview = List.of();
    previewSnapshot = List.of();

    table.getItems().clear();

    table.setPlaceholder(Ui.body("Generate a preview to review salary changes."));

    confirmButton.setDisable(true);

    minimumField.clearError();
    maximumField.clearError();
    percentageField.clearError();

    updateSummary();

    feedback.setText("");
  }

  private void reset() {
    mode.setValue(AdjustmentMode.RANGE);

    minimumSalary.clear();
    maximumSalary.clear();
    percentage.clear();

    invalidatePreview();
  }

  private void showFeedback(String message, String color) {

    feedback.setText(message);

    feedback.setStyle(
        """
        -fx-font-size: %dpx;
        -fx-text-fill: %s;
        """
            .formatted(Theme.FONT_LABEL, color));
  }
}
