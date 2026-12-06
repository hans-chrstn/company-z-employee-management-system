package com.companyz.ems.ui.view;

import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.model.NewHireRow;
import com.companyz.ems.ui.theme.Theme;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public final class NewHiresView extends VBox {

  private final List<NewHireRow> employees;

  private final DatePicker startDate = new DatePicker();
  private final DatePicker endDate = new DatePicker();

  private final TableView<NewHireRow> table = new TableView<>();

  private final Label feedback = new Label();

  private final Label resultCount = new Label("No report generated");

  private final Label reportPeriod = new Label();

  private final DateTimeFormatter dateFormatter =
      DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US);

  public NewHiresView(List<NewHireRow> employees) {
    this.employees = List.copyOf(Objects.requireNonNull(employees));

    setSpacing(24);
    setFillWidth(true);

    configureDates();
    configureFeedback();

    getChildren()
        .addAll(
            new PageHeader(
                "New employee hires", "View employees hired within a specified date range."),
            createFilterSection(),
            createResultsSection());

    configureListeners();
  }

  private void configureDates() {
    var today = LocalDate.now();

    startDate.setValue(today.minusMonths(1).withDayOfMonth(1));

    endDate.setValue(today);

    startDate.setEditable(false);
    endDate.setEditable(false);

    startDate.setPrefHeight(42);
    endDate.setPrefHeight(42);

    startDate.setPrefWidth(200);
    endDate.setPrefWidth(200);
  }

  private void configureListeners() {
    startDate.valueProperty().addListener((observable, previous, current) -> clearResults());

    endDate.valueProperty().addListener((observable, previous, current) -> clearResults());
  }

  private VBox createFilterSection() {
    var section = createSurface();

    var generate =
        new ActionButton("Generate report", ActionButton.Variant.PRIMARY, this::generateReport);

    var reset = new ActionButton("Reset", ActionButton.Variant.SECONDARY, this::reset);

    var controls = new FlowPane(16, 12);

    controls.setAlignment(Pos.BOTTOM_LEFT);

    controls
        .getChildren()
        .addAll(
            createDateField("Start date", startDate),
            createDateField("End date", endDate),
            generate,
            reset);

    var description = new Label("Both the start and end dates are included.");

    description.setWrapText(true);

    description.setStyle(
        """
        -fx-font-size: 12px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    section
        .getChildren()
        .addAll(createSectionTitle("Reporting period"), controls, description, feedback);

    return section;
  }

  private VBox createResultsSection() {
    var section = createSurface();

    var spacer = new Region();

    HBox.setHgrow(spacer, Priority.ALWAYS);

    resultCount.setStyle(
        """
        -fx-font-size: 13px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    var heading = new HBox(12, createSectionTitle("New hires"), spacer, resultCount);

    heading.setAlignment(Pos.CENTER_LEFT);

    configureTable();

    reportPeriod.setWrapText(true);

    reportPeriod.setStyle(
        """
        -fx-font-size: 13px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    var notice = new Label("Demonstration records — not connected to MySQL.");

    notice.setStyle(
        """
        -fx-font-size: 12px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    section.getChildren().addAll(heading, table, reportPeriod, notice);

    return section;
  }

  private void configureTable() {
    table.getColumns().add(createColumn("Employee ID", NewHireRow::employeeId, 100));

    table.getColumns().add(createColumn("Employee name", NewHireRow::name, 180));

    table.getColumns().add(createColumn("Division", NewHireRow::division, 160));

    table.getColumns().add(createColumn("Job title", NewHireRow::jobTitle, 180));

    var hireDateColumn = createColumn("Hire date", NewHireRow::hireDate, 130);

    hireDateColumn.setSortType(TableColumn.SortType.DESCENDING);

    table.getColumns().add(hireDateColumn);

    table.getSortOrder().add(hireDateColumn);

    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

    table.setPrefHeight(340);
    table.setMinHeight(220);
    table.setFixedCellSize(38);

    table.setPlaceholder(new Label("Generate a report to display new hires."));

    table.setStyle(
        """
        -fx-background-color: %s;
        -fx-border-color: %s;
        -fx-border-radius: 6px;
        """
            .formatted(Theme.SURFACE, Theme.BORDER));
  }

  private void generateReport() {
    clearResults();

    var start = startDate.getValue();
    var end = endDate.getValue();

    if (start == null || end == null) {
      showFeedback("Both reporting dates are required.", true);

      return;
    }

    if (start.isAfter(end)) {
      showFeedback("Start date cannot be after the end date.", true);

      return;
    }

    var matches =
        employees.stream()
            .filter(employee ->
                !employee.hireDate().isBefore(start) && !employee.hireDate().isAfter(end))
            .sorted(
                Comparator.comparing(NewHireRow::hireDate)
                    .reversed()
                    .thenComparingInt(NewHireRow::employeeId))
            .toList();

    table.getItems().setAll(matches);

    table.sort();

    resultCount.setText(matches.size() + " employee(s) found");

    reportPeriod.setText(
        "Showing hires from %s through %s."
            .formatted(start.format(dateFormatter), end.format(dateFormatter)));

    table.setPlaceholder(new Label("No employees were hired within this date range."));

    if (matches.isEmpty()) {
      showFeedback("No matching employees found.", false);
    }
  }

  private void clearResults() {
    table.getItems().clear();

    resultCount.setText("No report generated");
    reportPeriod.setText("");

    table.setPlaceholder(new Label("Generate a report to display new hires."));

    feedback.setVisible(false);
    feedback.setManaged(false);
  }

  private void reset() {
    var today = LocalDate.now();

    startDate.setValue(today.minusMonths(1).withDayOfMonth(1));

    endDate.setValue(today);

    clearResults();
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
            .formatted(error ? Theme.ERROR : Theme.TEXT_SECONDARY));

    feedback.setManaged(true);
    feedback.setVisible(true);
  }

  private <T> TableColumn<NewHireRow, T> createColumn(
      String title, Function<NewHireRow, T> value, double preferredWidth) {
    var column = new TableColumn<NewHireRow, T>(title);

    column.setPrefWidth(preferredWidth);

    column.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(value.apply(data.getValue())));

    return column;
  }

  private VBox createDateField(String name, DatePicker control) {
    var label = new Label(name);

    label.setLabelFor(control);

    label.setStyle(
        """
        -fx-font-size: 13px;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_PRIMARY));

    return new VBox(8, label, control);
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
