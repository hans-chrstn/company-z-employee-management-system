package com.companyz.ems.ui.view;

import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.theme.Theme;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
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

  private final TableView<SalaryAdjustment> table = new TableView<>();

  private final Label feedback = new Label();
  private final Label affectedCount = new Label("0 employees");
  private final Label totalIncrease = new Label("$0.00");

  private final NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);

  private final ActionButton confirmButton =
      new ActionButton("Confirm increase", ActionButton.Variant.PRIMARY, this::applyIncrease);

  private List<SalaryAdjustment> preview = List.of();
  private List<EmployeeRow> previewSnapshot = List.of();

  public SalaryManagementView(ObservableList<EmployeeRow> employees) {
    this.employees = Objects.requireNonNull(employees);

    setSpacing(24);
    setFillWidth(true);

    configureFeedback();

    getChildren()
        .addAll(
            new PageHeader("Salary management", "Apply percentage-based salary increases."),
            createAdjustmentSection(),
            createPreviewSection());

    configureListeners();

    invalidatePreview();
  }

  private VBox createAdjustmentSection() {
    var section = createSurface();

    mode.getItems().setAll(AdjustmentMode.values());

    mode.setValue(AdjustmentMode.RANGE);
    mode.setPrefHeight(42);
    mode.setMaxWidth(Double.MAX_VALUE);

    minimumSalary.setPromptText("40000.00");
    maximumSalary.setPromptText("60000.00");
    percentage.setPromptText("5");

    var minimumField = createField("Minimum salary ($)", minimumSalary);

    var maximumField = createField("Maximum salary ($)", maximumSalary);

    var percentageField = createField("Increase (%)", percentage);

    var fields = new HBox(16, minimumField, maximumField, percentageField);

    for (var field : fields.getChildren()) {
      HBox.setHgrow(field, Priority.ALWAYS);
    }

    var spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    var previewButton =
        new ActionButton("Preview adjustment", ActionButton.Variant.PRIMARY, this::previewIncrease);

    var actions = new HBox(12, spacer, previewButton);

    actions.setAlignment(Pos.CENTER_RIGHT);

    var explanation =
        new Label(
            "Range adjustments include both salary boundaries. "
                + "Below-amount adjustments exclude the maximum.");

    explanation.setWrapText(true);

    explanation.setStyle(
        """
        -fx-font-size: 12px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    section
        .getChildren()
        .addAll(
            createSectionTitle("Salary adjustment"),
            new VBox(8, new Label("Adjustment type"), mode),
            fields,
            explanation,
            feedback,
            actions);

    return section;
  }

  private VBox createPreviewSection() {
    var section = createSurface();

    var spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    affectedCount.setStyle(
        """
        -fx-font-size: 13px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    var heading = new HBox(12, createSectionTitle("Affected employees"), spacer, affectedCount);

    heading.setAlignment(Pos.CENTER_LEFT);

    configureTable();

    var totalLabel = new Label("Total annual salary increase");

    totalLabel.setStyle(
        """
        -fx-font-size: 12px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    totalIncrease.setStyle(
        """
        -fx-font-size: 24px;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_PRIMARY));

    var summary = new VBox(6, totalLabel, totalIncrease);

    var actionSpacer = new Region();
    HBox.setHgrow(actionSpacer, Priority.ALWAYS);

    var reset = new ActionButton("Reset", ActionButton.Variant.SECONDARY, this::reset);

    confirmButton.setDisable(true);

    var actions = new HBox(12, summary, actionSpacer, reset, confirmButton);

    actions.setAlignment(Pos.CENTER_LEFT);

    var notice = new Label("Prototype only — salary changes are stored in memory.");

    notice.setWrapText(true);

    notice.setStyle(
        """
        -fx-font-size: 12px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    section.getChildren().addAll(heading, table, actions, notice);

    return section;
  }

  private void configureTable() {
    table.getColumns().add(createColumn("ID", adjustment -> adjustment.employee().id(), 70));

    table
        .getColumns()
        .add(createColumn("Employee", adjustment -> adjustment.employee().name(), 160));

    table
        .getColumns()
        .add(createMoneyColumn("Current salary", adjustment -> adjustment.employee().salary()));

    table.getColumns().add(createMoneyColumn("Increase", SalaryAdjustment::increase));

    table.getColumns().add(createMoneyColumn("New salary", SalaryAdjustment::newSalary));

    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

    table.setPlaceholder(new Label("Preview an adjustment to see affected employees."));

    table.setPrefHeight(280);
    table.setMinHeight(200);
    table.setFixedCellSize(38);

    table.setStyle(
        """
        -fx-background-color: %s;
        -fx-border-color: %s;
        -fx-border-radius: 6px;
        """
            .formatted(Theme.SURFACE, Theme.BORDER));
  }

  private <T> TableColumn<SalaryAdjustment, T> createColumn(
      String title, Function<SalaryAdjustment, T> value, double width) {
    var column = new TableColumn<SalaryAdjustment, T>(title);

    column.setPrefWidth(width);

    column.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(value.apply(data.getValue())));

    return column;
  }

  private TableColumn<SalaryAdjustment, BigDecimal> createMoneyColumn(
      String title, Function<SalaryAdjustment, BigDecimal> value) {
    var column = createColumn(title, value, 130);

    column.setCellFactory(tableColumn ->
        new TableCell<SalaryAdjustment, BigDecimal>() {

          @Override
          protected void updateItem(BigDecimal amount, boolean empty) {
            super.updateItem(amount, empty);

            setText(empty || amount == null ? null : currency.format(amount));
          }
        });

    return column;
  }

  private void configureListeners() {
    mode.valueProperty()
        .addListener((observable, oldValue, newValue) -> {
          minimumSalary.setDisable(newValue == AdjustmentMode.BELOW_AMOUNT);

          invalidatePreview();
        });

    minimumSalary
        .textProperty()
        .addListener((observable, oldValue, newValue) -> invalidatePreview());

    maximumSalary
        .textProperty()
        .addListener((observable, oldValue, newValue) -> invalidatePreview());

    percentage.textProperty().addListener((observable, oldValue, newValue) -> invalidatePreview());
  }

  private void previewIncrease() {
    invalidatePreview();

    try {
      var maximum = parseAmount(maximumSalary, "Maximum salary");

      var increasePercentage = parseAmount(percentage, "Increase percentage");

      if (maximum.signum() <= 0) {
        throw new IllegalArgumentException("Maximum salary must be positive.");
      }

      if (increasePercentage.signum() <= 0) {
        throw new IllegalArgumentException("Increase percentage must be positive.");
      }

      BigDecimal minimum = BigDecimal.ZERO;

      if (mode.getValue() == AdjustmentMode.RANGE) {
        minimum = parseAmount(minimumSalary, "Minimum salary");

        if (minimum.signum() < 0) {
          throw new IllegalArgumentException("Minimum salary cannot be negative.");
        }

        if (minimum.compareTo(maximum) > 0) {
          throw new IllegalArgumentException("Minimum salary cannot exceed maximum salary.");
        }
      }

      var multiplier = BigDecimal.ONE.add(increasePercentage.movePointLeft(2));

      var adjustments = new ArrayList<SalaryAdjustment>();

      for (var employee : employees) {
        var currentSalary = employee.salary();

        boolean qualifies =
            switch (mode.getValue()) {
              case RANGE ->
                  currentSalary.compareTo(minimum) >= 0 && currentSalary.compareTo(maximum) <= 0;

              case BELOW_AMOUNT -> currentSalary.compareTo(maximum) < 0;
            };

        if (!qualifies) {
          continue;
        }

        var newSalary = currentSalary.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);

        if (newSalary.compareTo(currentSalary) > 0) {
          adjustments.add(new SalaryAdjustment(employee, newSalary));
        }
      }

      preview = List.copyOf(adjustments);
      previewSnapshot = List.copyOf(employees);

      table.getItems().setAll(preview);

      updateSummary();

      confirmButton.setDisable(preview.isEmpty());

      if (preview.isEmpty()) {
        showFeedback("No salary changes match this adjustment.", false);
      } else {
        showFeedback("Preview ready. Review the changes before confirming.", false);
      }

    } catch (IllegalArgumentException exception) {
      showFeedback(exception.getMessage(), true);
    }
  }

  private void applyIncrease() {
    if (preview.isEmpty()) {
      return;
    }

    if (!employees.equals(previewSnapshot)) {
      invalidatePreview();

      showFeedback("Employee records changed. Generate a new preview.", true);

      return;
    }

    var dialog = new Alert(Alert.AlertType.CONFIRMATION);

    dialog.initOwner(getScene().getWindow());

    dialog.setTitle("Confirm salary increase");

    dialog.setHeaderText("Update " + preview.size() + " employee salary record(s)?");

    dialog.setContentText(
        """
        Total annual salary increase: %s

        Confirming will apply these changes to the demonstration records.
        """
            .formatted(currency.format(calculateTotalIncrease())));

    var result = dialog.showAndWait();

    if (result.isEmpty() || result.get() != ButtonType.OK) {
      return;
    }

    if (!employees.equals(previewSnapshot)) {
      invalidatePreview();

      showFeedback("Employee records changed. Generate a new preview.", true);

      return;
    }

    var replacements = new HashMap<Integer, EmployeeRow>();

    for (var adjustment : preview) {
      var employee = adjustment.employee();

      replacements.put(employee.id(), employee.withSalary(adjustment.newSalary()));
    }

    var updatedEmployees =
        employees.stream()
            .map(employee -> replacements.getOrDefault(employee.id(), employee))
            .toList();

    int updatedCount = preview.size();

    var increase = calculateTotalIncrease();

    employees.setAll(updatedEmployees);

    invalidatePreview();

    showFeedback(
        "%d salary record(s) updated. Total annual increase: %s."
            .formatted(updatedCount, currency.format(increase)),
        false);
  }

  private BigDecimal parseAmount(TextField field, String name) {
    var text = field.getText().strip();

    if (text.isEmpty()) {
      throw new IllegalArgumentException(name + " is required.");
    }

    if (!text.matches("-?\\d{1,12}(\\.\\d{1,2})?")) {
      throw new IllegalArgumentException(
          name + " must be a number with at most two decimal places.");
    }

    return new BigDecimal(text);
  }

  private BigDecimal calculateTotalIncrease() {
    return preview.stream()
        .map(SalaryAdjustment::increase)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  private void updateSummary() {
    affectedCount.setText(preview.size() + " employee(s)");

    totalIncrease.setText(currency.format(calculateTotalIncrease()));
  }

  private void invalidatePreview() {
    preview = List.of();
    previewSnapshot = List.of();

    table.getItems().clear();

    confirmButton.setDisable(true);

    updateSummary();

    feedback.setVisible(false);
    feedback.setManaged(false);
  }

  private void reset() {
    mode.setValue(AdjustmentMode.RANGE);

    minimumSalary.clear();
    maximumSalary.clear();
    percentage.clear();

    invalidatePreview();
  }

  private void configureFeedback() {
    feedback.setWrapText(true);
    feedback.setVisible(false);
    feedback.setManaged(false);
  }

  private void showFeedback(String message, boolean error) {
    feedback.setText(message);

    feedback.setStyle(
        """
        -fx-font-size: 13px;
        -fx-text-fill: %s;
        """
            .formatted(error ? Theme.ERROR : Theme.TEXT_PRIMARY));

    feedback.setManaged(true);
    feedback.setVisible(true);
  }

  private VBox createField(String name, TextField control) {
    var label = new Label(name);

    label.setLabelFor(control);

    label.setStyle(
        """
        -fx-font-size: 13px;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_PRIMARY));

    control.setMinHeight(42);
    control.setMaxWidth(Double.MAX_VALUE);

    var field = new VBox(8, label, control);

    field.setMaxWidth(Double.MAX_VALUE);

    return field;
  }

  private Label createSectionTitle(String title) {
    var label = new Label(title);

    label.setStyle(
        """
        -fx-font-size: 18px;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_PRIMARY));

    return label;
  }

  private VBox createSurface() {
    var surface = new VBox(16);

    surface.setPadding(new Insets(20));

    surface.setStyle(
        """
        -fx-background-color: %s;
        -fx-background-radius: 8px;
        -fx-border-color: %s;
        -fx-border-radius: 8px;
        """
            .formatted(Theme.SURFACE, Theme.BORDER));

    return surface;
  }
}
