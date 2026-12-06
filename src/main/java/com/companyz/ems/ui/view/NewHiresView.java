package com.companyz.ems.ui.view;

import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.FormField;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.component.Ui;
import com.companyz.ems.ui.model.NewHireRow;
import com.companyz.ems.ui.theme.Theme;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

public final class NewHiresView extends VBox {

  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("MMM d, uuuu", Locale.US);

  private final List<NewHireRow> employees;

  private final DatePicker startDate = new DatePicker();
  private final DatePicker endDate = new DatePicker();

  private final FormField startField = new FormField("Start date", startDate);

  private final FormField endField = new FormField("End date", endDate);

  private final TableView<NewHireRow> table = new TableView<>();

  private final Label resultCount = Ui.body("");

  private final Label reportPeriod = Ui.caption("");

  public NewHiresView(List<NewHireRow> employees) {
    this.employees = List.copyOf(Objects.requireNonNull(employees));

    setSpacing(Theme.SPACE_6);
    setFillWidth(true);

    configureDates();
    configureTable();

    getChildren()
        .addAll(
            new PageHeader("New hires", "View employees hired within a selected date range."),
            createFilterSection(),
            Ui.divider(),
            createResultsSection());

    configureListeners();
    clearResults();
  }

  private void configureDates() {
    startDate.setEditable(false);
    endDate.setEditable(false);

    startField.setPrefWidth(180);
    endField.setPrefWidth(180);

    restoreDefaultDates();
  }

  private void restoreDefaultDates() {
    var today = LocalDate.now();

    startDate.setValue(today.minusMonths(1).withDayOfMonth(1));

    endDate.setValue(today);
  }

  private VBox createFilterSection() {
    var generate =
        new ActionButton("Generate report", ActionButton.Variant.PRIMARY, this::generateReport);

    var reset = new ActionButton("Reset", ActionButton.Variant.SECONDARY, this::reset);

    var controls = new FlowPane(Theme.SPACE_3, Theme.SPACE_3);

    controls.setAlignment(Pos.CENTER_LEFT);
    controls.setRowValignment(VPos.BOTTOM);

    controls.getChildren().addAll(startField, endField, generate, reset);

    return new VBox(Theme.SPACE_3, controls, Ui.caption("Both reporting dates are inclusive."));
  }

  private VBox createResultsSection() {
    return new VBox(
        Theme.SPACE_3, Ui.sectionTitle("Report results"), resultCount, reportPeriod, table);
  }

  private void configureTable() {
    table.getColumns().add(Ui.column("ID", NewHireRow::employeeId, 70));

    table.getColumns().add(Ui.column("Employee name", NewHireRow::name, 180));

    table.getColumns().add(Ui.column("Division", NewHireRow::division, 150));

    table.getColumns().add(Ui.column("Job title", NewHireRow::jobTitle, 180));

    var hireDateColumn = Ui.column("Hire date", NewHireRow::hireDate, 125);

    hireDateColumn.setSortType(TableColumn.SortType.DESCENDING);

    table.getColumns().add(hireDateColumn);

    table.getSortOrder().add(hireDateColumn);

    Ui.configureTable(table, "Generate a report to display new hires.");

    Ui.fitTable(table, 4, 10);
  }

  private void configureListeners() {
    startDate.valueProperty().addListener((observable, previous, current) -> clearResults());

    endDate.valueProperty().addListener((observable, previous, current) -> clearResults());
  }

  private void generateReport() {
    clearResults();

    var start = startDate.getValue();
    var end = endDate.getValue();

    boolean valid = true;

    if (start == null) {
      startField.setError("Start date is required.");
      startDate.requestFocus();
      valid = false;
    }

    if (end == null) {
      endField.setError("End date is required.");

      if (valid) {
        endDate.requestFocus();
      }

      valid = false;
    }

    if (!valid) {
      return;
    }

    if (start.isAfter(end)) {
      endField.setError("End date cannot precede the start date.");

      endDate.requestFocus();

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

    table.setPlaceholder(Ui.body("No employees were hired within this date range."));

    Ui.fitTable(table, 4, 10);

    resultCount.setText(
        matches.size() + (matches.size() == 1 ? " employee found" : " employees found"));

    reportPeriod.setText("%s — %s".formatted(start.format(DATE_FORMAT), end.format(DATE_FORMAT)));

    reportPeriod.setManaged(true);
    reportPeriod.setVisible(true);
  }

  private void clearResults() {
    startField.clearError();
    endField.clearError();

    table.getItems().clear();

    table.setPlaceholder(Ui.body("Generate a report to display new hires."));

    Ui.fitTable(table, 4, 10);

    resultCount.setText("No report generated.");

    reportPeriod.setText("");
    reportPeriod.setVisible(false);
    reportPeriod.setManaged(false);
  }

  private void reset() {
    restoreDefaultDates();
    clearResults();
  }
}
