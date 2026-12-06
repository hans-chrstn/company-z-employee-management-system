package com.companyz.ems.ui.view;

import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.model.PayrollRow;
import com.companyz.ems.ui.theme.Theme;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public final class ReportsView extends VBox {

  private enum ReportType {
    PAY_BY_JOB_TITLE("Monthly pay by job title"),
    PAY_BY_DIVISION("Monthly pay by division"),
    EMPLOYEES_BY_JOB_TITLE("Employees grouped by job title");

    private final String title;

    ReportType(String title) {
      this.title = title;
    }

    @Override
    public String toString() {
      return title;
    }
  }

  private record PayrollSummary(
      String group, long employeeCount, int statementCount, BigDecimal totalEarnings) {}

  private final List<EmployeeRow> employees;
  private final List<PayrollRow> payroll;

  private final ComboBox<ReportType> reportType = new ComboBox<>();

  private final ComboBox<Month> month = new ComboBox<>();

  private final Spinner<Integer> year = new Spinner<>(1900, 2100, YearMonth.now().getYear());

  private final VBox periodControls = new VBox(8);

  private final VBox results = new VBox(16);

  private final Label reportTitle = new Label("Report results");

  private final Label reportDescription = new Label("Generate a report to display results.");

  private final Label summary = new Label();

  private final NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);

  public ReportsView(List<EmployeeRow> employees, List<PayrollRow> payroll) {
    this.employees = Objects.requireNonNull(employees);
    this.payroll = Objects.requireNonNull(payroll);

    setSpacing(24);
    setFillWidth(true);

    configureFilters();

    getChildren()
        .addAll(
            new PageHeader("Management reports", "Generate employee and payroll reports."),
            createFilterSection(),
            createResultsSection());

    configureListeners();

    clearResults();
  }

  private void configureFilters() {
    reportType.getItems().setAll(ReportType.values());

    reportType.setValue(ReportType.PAY_BY_JOB_TITLE);

    reportType.setMaxWidth(Double.MAX_VALUE);
    reportType.setPrefHeight(42);

    month.getItems().setAll(Month.values());

    month.setConverter(
        new StringConverter<Month>() {

          @Override
          public String toString(Month value) {
            return value == null ? "" : value.getDisplayName(TextStyle.FULL, Locale.US);
          }

          @Override
          public Month fromString(String value) {
            return Month.valueOf(value.toUpperCase(Locale.ROOT));
          }
        });

    var latestMonth =
        payroll.stream()
            .map(statement -> YearMonth.from(statement.payDate()))
            .max(Comparator.naturalOrder())
            .orElse(YearMonth.now());

    month.setValue(latestMonth.getMonth());
    month.setPrefWidth(160);
    month.setPrefHeight(42);

    year.getValueFactory().setValue(latestMonth.getYear());

    year.setPrefWidth(110);
    year.setPrefHeight(42);
    year.setEditable(false);
  }

  private void configureListeners() {
    reportType
        .valueProperty()
        .addListener((observable, previous, current) -> {
          updatePeriodControls();
          clearResults();
        });

    month.valueProperty().addListener((observable, previous, current) -> clearResults());

    year.valueProperty().addListener((observable, previous, current) -> clearResults());
  }

  private VBox createFilterSection() {
    var section = createSurface();

    var reportField = createField("Report type", reportType);

    var periodFields = new FlowPane(12, 12);

    periodFields.getChildren().addAll(createField("Month", month), createField("Year", year));

    periodControls.getChildren().add(periodFields);

    var generate =
        new ActionButton("Generate report", ActionButton.Variant.PRIMARY, this::generateReport);

    var explanation =
        new Label(
            "Monthly payroll reports use historical earnings. "
                + "Employee grouping uses current employee records.");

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
            createSectionTitle("Report configuration"),
            reportField,
            periodControls,
            explanation,
            generate);

    updatePeriodControls();

    return section;
  }

  private VBox createResultsSection() {
    var section = createSurface();

    reportTitle.setStyle(
        """
        -fx-font-size: 18px;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_PRIMARY));

    reportDescription.setWrapText(true);

    reportDescription.setStyle(
        """
        -fx-font-size: 13px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    summary.setWrapText(true);

    summary.setStyle(
        """
        -fx-font-size: 16px;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_PRIMARY));

    var notice = new Label("Demonstration data — not connected to MySQL.");

    notice.setStyle(
        """
        -fx-font-size: 12px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    section.getChildren().addAll(reportTitle, reportDescription, results, summary, notice);

    return section;
  }

  private void updatePeriodControls() {
    boolean requiresPeriod = reportType.getValue() != ReportType.EMPLOYEES_BY_JOB_TITLE;

    periodControls.setVisible(requiresPeriod);
    periodControls.setManaged(requiresPeriod);
  }

  private void generateReport() {
    switch (reportType.getValue()) {
      case PAY_BY_JOB_TITLE ->
          generatePayrollReport("Monthly pay by job title", "Job title", PayrollRow::jobTitle);

      case PAY_BY_DIVISION ->
          generatePayrollReport("Monthly pay by division", "Division", PayrollRow::division);

      case EMPLOYEES_BY_JOB_TITLE -> generateEmployeeReport();
    }
  }

  private void generatePayrollReport(
      String title, String groupHeading, Function<PayrollRow, String> classifier) {
    var selectedMonth = YearMonth.of(year.getValue(), month.getValue());

    var statements =
        payroll.stream()
            .filter(statement -> YearMonth.from(statement.payDate()).equals(selectedMonth))
            .toList();

    var groups =
        statements.stream()
            .collect(Collectors.groupingBy(classifier, TreeMap::new, Collectors.toList()));

    var rows =
        groups.entrySet().stream()
            .map(entry ->
                new PayrollSummary(
                    entry.getKey(),
                    entry.getValue().stream().map(PayrollRow::employeeId).distinct().count(),
                    entry.getValue().size(),
                    entry.getValue().stream()
                        .map(PayrollRow::earnings)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)))
            .toList();

    var totalEarnings =
        rows.stream().map(PayrollSummary::totalEarnings).reduce(BigDecimal.ZERO, BigDecimal::add);

    var table = new TableView<PayrollSummary>();

    table.getColumns().add(createColumn(groupHeading, PayrollSummary::group, 180));

    table.getColumns().add(createColumn("Employees paid", PayrollSummary::employeeCount, 130));

    table.getColumns().add(createColumn("Pay statements", PayrollSummary::statementCount, 130));

    table.getColumns().add(createMoneyColumn("Total earnings", PayrollSummary::totalEarnings));

    configureTable(table);

    table.getItems().setAll(rows);

    table.setPlaceholder(new Label("No payroll records found for this month."));

    reportTitle.setText(title);

    reportDescription.setText(
        selectedMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.US)
            + " "
            + selectedMonth.getYear()
            + " — "
            + statements.size()
            + " pay statement(s)");

    summary.setText("Total gross earnings: " + currency.format(totalEarnings));

    results.getChildren().setAll(table);
  }

  private void generateEmployeeReport() {
    var groupedEmployees =
        employees.stream()
            .sorted(
                Comparator.comparing(EmployeeRow::jobTitle, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(EmployeeRow::name, String.CASE_INSENSITIVE_ORDER)
                    .thenComparingInt(EmployeeRow::id))
            .toList();

    var table = new TableView<EmployeeRow>();

    table.getColumns().add(createColumn("Job title", EmployeeRow::jobTitle, 180));

    table.getColumns().add(createColumn("Employee ID", EmployeeRow::id, 100));

    table.getColumns().add(createColumn("Employee name", EmployeeRow::name, 180));

    table.getColumns().add(createColumn("Division", EmployeeRow::division, 160));

    configureTable(table);

    // Preserve the grouping by job title.
    for (var column : table.getColumns()) {
      column.setSortable(false);
    }

    table.getItems().setAll(groupedEmployees);

    table.setPlaceholder(new Label("No employee records found."));

    long jobTitles = groupedEmployees.stream().map(EmployeeRow::jobTitle).distinct().count();

    reportTitle.setText("Employees grouped by job title");

    reportDescription.setText("Current employee assignments.");

    summary.setText(
        "%d employee(s) across %d job title(s).".formatted(groupedEmployees.size(), jobTitles));

    results.getChildren().setAll(table);
  }

  private <R, T> TableColumn<R, T> createColumn(
      String title, Function<R, T> value, double preferredWidth) {
    var column = new TableColumn<R, T>(title);

    column.setPrefWidth(preferredWidth);

    column.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(value.apply(data.getValue())));

    return column;
  }

  private TableColumn<PayrollSummary, BigDecimal> createMoneyColumn(
      String title, Function<PayrollSummary, BigDecimal> value) {
    var column = createColumn(title, value, 150);

    column.setCellFactory(tableColumn ->
        new TableCell<PayrollSummary, BigDecimal>() {

          @Override
          protected void updateItem(BigDecimal amount, boolean empty) {
            super.updateItem(amount, empty);

            setText(empty || amount == null ? null : currency.format(amount));

            setAlignment(Pos.CENTER_RIGHT);
          }
        });

    return column;
  }

  private <T> void configureTable(TableView<T> table) {
    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

    table.setPrefHeight(340);
    table.setMinHeight(220);
    table.setFixedCellSize(38);

    table.setStyle(
        """
        -fx-background-color: %s;
        -fx-border-color: %s;
        -fx-border-radius: 6px;
        """
            .formatted(Theme.SURFACE, Theme.BORDER));
  }

  private void clearResults() {
    reportTitle.setText("Report results");

    reportDescription.setText("Generate a report to display results.");

    summary.setText("");

    var placeholder = new Label("No report generated.");

    placeholder.setPadding(new Insets(32));

    placeholder.setStyle(
        """
        -fx-font-size: 14px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    results.getChildren().setAll(placeholder);
  }

  private VBox createField(String name, Region control) {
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
