package com.companyz.ems.ui.view;

import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.FormField;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.component.Ui;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.model.PayrollRow;
import com.companyz.ems.ui.theme.Theme;
import java.math.BigDecimal;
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
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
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

  private final HBox periodControls = new HBox(Theme.SPACE_3);

  private final VBox results = new VBox(Theme.SPACE_4);

  private final Label explanation = Ui.caption("");

  public ReportsView(List<EmployeeRow> employees, List<PayrollRow> payroll) {

    this.employees = List.copyOf(Objects.requireNonNull(employees));
    this.payroll = List.copyOf(Objects.requireNonNull(payroll));

    setSpacing(Theme.SPACE_6);
    setFillWidth(true);

    configureFilters();

    getChildren()
        .addAll(
            new PageHeader("Management reports", "Generate employee and payroll reports."),
            createFilterSection(),
            Ui.divider(),
            results);

    configureListeners();

    updatePeriodControls();

    clearResults();
  }

  private void configureFilters() {

    reportType.getItems().setAll(ReportType.values());
    reportType.setValue(ReportType.PAY_BY_JOB_TITLE);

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

    year.getValueFactory().setValue(latestMonth.getYear());

    year.setEditable(false);

    explanation.setWrapText(true);
  }

  private VBox createFilterSection() {

    var typeField = new FormField("Report type", reportType);

    typeField.setPrefWidth(285);

    var monthField = new FormField("Month", month);

    monthField.setPrefWidth(145);

    var yearField = new FormField("Year", year);

    yearField.setPrefWidth(105);

    periodControls.getChildren().addAll(monthField, yearField);

    periodControls.setAlignment(Pos.BOTTOM_LEFT);

    var generate =
        new ActionButton("Generate report", ActionButton.Variant.PRIMARY, this::generateReport);

    var controls = new FlowPane(Theme.SPACE_3, Theme.SPACE_3);

    controls.setAlignment(Pos.CENTER_LEFT);
    controls.setRowValignment(VPos.BOTTOM);

    controls.getChildren().addAll(typeField, periodControls, generate);

    return new VBox(Theme.SPACE_3, controls, explanation);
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

  private void updatePeriodControls() {

    boolean monthly = reportType.getValue() != ReportType.EMPLOYEES_BY_JOB_TITLE;

    periodControls.setManaged(monthly);
    periodControls.setVisible(monthly);

    explanation.setText(
        monthly
            ? "Uses historical gross earnings for the selected month, "
                + "grouped by current employment assignments."
            : "Groups employees by their current job titles.");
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

    long employeesPaid = statements.stream().map(PayrollRow::employeeId).distinct().count();

    var table = new TableView<PayrollSummary>();

    table.getColumns().add(Ui.column(groupHeading, PayrollSummary::group, 180));

    table.getColumns().add(Ui.column("Employees paid", PayrollSummary::employeeCount, 125));

    table.getColumns().add(Ui.column("Pay statements", PayrollSummary::statementCount, 125));

    table.getColumns().add(Ui.moneyColumn("Total earnings", PayrollSummary::totalEarnings, 150));

    Ui.configureTable(table, "No payroll records found for this month.");

    table.getItems().setAll(rows);

    Ui.fitTable(table, 4, 10);

    String period =
        selectedMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.US)
            + " "
            + selectedMonth.getYear();

    var amount = Ui.label(Ui.money(totalEarnings), 32, Theme.TEXT_PRIMARY, true);

    var financialSummary =
        new VBox(
            Theme.SPACE_1,
            Ui.caption("Total gross earnings"),
            amount,
            Ui.body(
                "%d employees paid · %d statements".formatted(employeesPaid, statements.size())));

    results
        .getChildren()
        .setAll(Ui.sectionTitle(title), Ui.caption(period), financialSummary, table);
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

    table.getColumns().add(Ui.column("Job title", EmployeeRow::jobTitle, 180));

    table.getColumns().add(Ui.column("Employee ID", EmployeeRow::id, 100));

    table.getColumns().add(Ui.column("Employee name", EmployeeRow::name, 180));

    table.getColumns().add(Ui.column("Division", EmployeeRow::division, 160));

    Ui.configureTable(table, "No employee records found.");

    table.getItems().setAll(groupedEmployees);

    for (var column : table.getColumns()) {

      column.setSortable(false);
    }

    Ui.fitTable(table, 4, 10);

    long jobTitles = groupedEmployees.stream().map(EmployeeRow::jobTitle).distinct().count();

    results
        .getChildren()
        .setAll(
            Ui.sectionTitle("Employees grouped by job title"),
            Ui.body(
                "%d employees across %d job titles.".formatted(groupedEmployees.size(), jobTitles)),
            table);
  }

  private void clearResults() {

    results
        .getChildren()
        .setAll(
            Ui.sectionTitle("Report results"),
            Ui.body("Select a report type and generate a report."));
  }
}
