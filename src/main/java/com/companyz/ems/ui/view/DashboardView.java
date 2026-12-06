package com.companyz.ems.ui.view;

import com.companyz.ems.security.UserSession;
import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.component.Ui;
import com.companyz.ems.ui.icon.Icon;
import com.companyz.ems.ui.icon.IconView;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.model.NewHireRow;
import com.companyz.ems.ui.model.PayrollRow;
import com.companyz.ems.ui.navigation.Route;
import com.companyz.ems.ui.theme.Theme;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javafx.geometry.Pos;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public final class DashboardView extends VBox {

  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("MMMM d, uuuu", Locale.US);

  private final UserSession session;

  private final Consumer<Route> onNavigate;

  private final List<EmployeeRow> employees;

  private final List<PayrollRow> payroll;

  private final Optional<EmployeeRow> ownEmployee;

  private final List<NewHireRow> newHires;

  public DashboardView(
      UserSession session,
      List<EmployeeRow> employees,
      List<PayrollRow> payroll,
      Optional<EmployeeRow> ownEmployee,
      List<NewHireRow> newHires,
      Consumer<Route> onNavigate) {

    this.session = Objects.requireNonNull(session);

    this.employees = List.copyOf(employees);

    this.payroll = List.copyOf(payroll);

    this.ownEmployee = Objects.requireNonNull(ownEmployee);

    this.newHires = List.copyOf(newHires);

    this.onNavigate = Objects.requireNonNull(onNavigate);

    setSpacing(Theme.SPACE_8);

    setFillWidth(true);

    if (session.isAdmin()) {
      buildAdminDashboard();
    } else {
      validateEmployeeData();

      buildEmployeeDashboard();
    }
  }

  private void validateEmployeeData() {

    if (!employees.isEmpty()) {
      throw new IllegalArgumentException(
          "Employee dashboard cannot receive administrative records.");
    }

    if (ownEmployee.isPresent() && ownEmployee.get().id() != session.employeeId()) {

      throw new IllegalArgumentException("Employee record does not belong to this session.");
    }

    if (payroll.stream().anyMatch(row -> row.employeeId() != session.employeeId())) {

      throw new IllegalArgumentException("Payroll records do not belong to this session.");
    }
  }

  private void buildAdminDashboard() {

    getChildren()
        .addAll(
            createAdminHeading(),
            createDivisionOverview(),
            Ui.divider(),
            createRecentHires(),
            Ui.divider(),
            createManagementActions());
  }

  private HBox createAdminHeading() {

    long divisions = employees.stream().map(EmployeeRow::division).distinct().count();

    long jobTitles = employees.stream().map(EmployeeRow::jobTitle).distinct().count();

    var heading =
        new PageHeader(
            "Workforce overview",
            "%d employees across %d divisions and %d job titles."
                .formatted(employees.size(), divisions, jobTitles));

    heading.setMinWidth(0);

    HBox.setHgrow(heading, Priority.ALWAYS);

    var add = action("Add employee", ActionButton.Variant.PRIMARY, Route.ADD_EMPLOYEE);

    add.setGraphic(new IconView(Icon.PLUS, Theme.TEXT_ON_PRIMARY));

    add.setGraphicTextGap(Theme.SPACE_2);

    var header = new HBox(Theme.SPACE_4, heading, add);

    header.setAlignment(Pos.CENTER_LEFT);

    return header;
  }

  private VBox createDivisionOverview() {

    var section = new VBox(Theme.SPACE_4);

    section.getChildren().add(Ui.sectionTitle("Employees by division"));

    var counts =
        employees.stream()
            .collect(
                Collectors.groupingBy(EmployeeRow::division, TreeMap::new, Collectors.counting()));

    if (counts.isEmpty()) {

      section.getChildren().add(Ui.body("No employee records are available."));

      return section;
    }

    var distribution = new VBox(Theme.SPACE_3);

    counts.forEach((division, count) -> {
      double fraction = count.doubleValue() / employees.size();

      var name = Ui.body(division);

      name.setMinWidth(150);
      name.setPrefWidth(170);

      var bar = createRatioBar(fraction, Theme.SURFACE_PRESSED);

      HBox.setHgrow(bar, Priority.ALWAYS);

      var value = Ui.label(Long.toString(count), Theme.FONT_LABEL, Theme.TEXT_PRIMARY, true);

      value.setMinWidth(32);
      value.setAlignment(Pos.CENTER_RIGHT);

      var row = new HBox(Theme.SPACE_4, name, bar, value);

      row.setAlignment(Pos.CENTER_LEFT);

      distribution.getChildren().add(row);
    });

    section.getChildren().add(distribution);

    return section;
  }

  private VBox createManagementActions() {

    var actions = new FlowPane(Theme.SPACE_3, Theme.SPACE_3);

    actions
        .getChildren()
        .addAll(
            action("Search employees", ActionButton.Variant.SECONDARY, Route.EMPLOYEES),
            action("Adjust salaries", ActionButton.Variant.SECONDARY, Route.SALARY_MANAGEMENT),
            action("Management reports", ActionButton.Variant.SECONDARY, Route.REPORTS));

    return new VBox(Theme.SPACE_4, Ui.sectionTitle("Management actions"), actions);
  }

  private void buildEmployeeDashboard() {

    String name = ownEmployee.map(EmployeeRow::firstName).orElse(session.username());

    String description =
        ownEmployee
            .map(employee -> employee.jobTitle() + " — " + employee.division())
            .orElse("Employee workspace");

    getChildren()
        .addAll(
            new PageHeader("Welcome, " + name, description),
            Ui.divider(),
            createLatestPay(),
            Ui.divider(),
            createPersonalInformation(),
            Ui.divider(),
            createRecentHires());
  }

  private VBox createLatestPay() {

    var section = new VBox(Theme.SPACE_4);

    var heading =
        createSectionHeading(
            "Latest pay statement",
            action("View pay history", ActionButton.Variant.PRIMARY, Route.PAY_HISTORY));

    section.getChildren().add(heading);

    var latest =
        payroll.stream()
            .max(Comparator.comparing(PayrollRow::payDate).thenComparingInt(PayrollRow::payId));

    if (latest.isEmpty()) {

      section.getChildren().add(Ui.body("No pay statements are available yet."));

      return section;
    }

    var statement = latest.get();

    var date = Ui.caption(statement.payDate().format(DATE_FORMAT));

    var amount = Ui.label(Ui.money(statement.netPay()), 36, Theme.TEXT_PRIMARY, true);

    var netPay = new VBox(Theme.SPACE_1, date, amount, Ui.body("Net pay"));

    section.getChildren().add(netPay);

    BigDecimal gross = statement.earnings();

    BigDecimal net = statement.netPay();

    if (gross.signum() > 0 && net.signum() >= 0 && net.compareTo(gross) <= 0) {

      double fraction = net.divide(gross, 6, RoundingMode.HALF_UP).doubleValue();

      var bar = createRatioBar(fraction, Theme.BORDER_STRONG);

      section.getChildren().add(bar);
    }

    var amounts = new FlowPane(Theme.SPACE_6, Theme.SPACE_2);

    amounts
        .getChildren()
        .addAll(
            Ui.body("Gross earnings: " + Ui.money(statement.earnings())),
            Ui.body("Deductions: " + Ui.money(statement.totalDeductions())));

    section.getChildren().add(amounts);

    return section;
  }

  private VBox createPersonalInformation() {

    var heading =
        createSectionHeading(
            "Personal information",
            action(
                "View your information",
                ActionButton.Variant.SECONDARY,
                Route.PERSONAL_INFORMATION));

    return new VBox(Theme.SPACE_2, heading, Ui.body("Review your employment and contact details."));
  }

  private VBox createRecentHires() {

    var today = LocalDate.now();

    var start = today.minusDays(29);

    var recent =
        newHires.stream()
            .filter(employee ->
                !employee.hireDate().isBefore(start) && !employee.hireDate().isAfter(today))
            .sorted(
                Comparator.comparing(NewHireRow::hireDate)
                    .reversed()
                    .thenComparingInt(NewHireRow::employeeId))
            .toList();

    var heading =
        createSectionHeading(
            "Recent hires",
            action("View new hires", ActionButton.Variant.SECONDARY, Route.NEW_HIRES));

    var description = Ui.caption("Last 30 days — " + recent.size() + " employee(s)");

    var section = new VBox(Theme.SPACE_3, heading, description);

    if (recent.isEmpty()) {

      section.getChildren().add(Ui.body("No employees were hired during this period."));

      return section;
    }

    var table = new TableView<NewHireRow>();

    table.getColumns().add(Ui.column("Employee", NewHireRow::name, 210));

    table.getColumns().add(Ui.column("Division", NewHireRow::division, 180));

    table.getColumns().add(Ui.column("Hire date", NewHireRow::hireDate, 130));

    Ui.configureTable(table, "No recent hires.");

    table.getItems().setAll(recent.stream().limit(5).toList());

    for (var column : table.getColumns()) {
      column.setSortable(false);
    }

    double height = 44 + Math.min(5, recent.size()) * Theme.TABLE_ROW_HEIGHT;

    table.setMinHeight(height);
    table.setPrefHeight(height);

    section.getChildren().add(table);

    if (recent.size() > 5) {

      section.getChildren().add(Ui.caption("Showing the five most recent hires."));
    }

    return section;
  }

  private StackPane createRatioBar(double fraction, String trackColor) {

    double ratio = Math.max(0, Math.min(1, fraction));

    var track = new StackPane();

    track.setMinWidth(0);
    track.setPrefWidth(180);

    track.setMinHeight(10);
    track.setPrefHeight(10);
    track.setMaxHeight(10);

    track.setStyle(
        """
        -fx-background-color: %s;
        -fx-background-radius: 5px;
        """
            .formatted(trackColor));

    var fill = new Region();

    fill.setMinWidth(0);
    fill.setPrefWidth(0);

    fill.setMaxHeight(10);

    fill.maxWidthProperty().bind(track.widthProperty().multiply(ratio));

    fill.setStyle(
        """
        -fx-background-color: %s;
        -fx-background-radius: 5px;
        """
            .formatted(Theme.PRIMARY));

    StackPane.setAlignment(fill, Pos.CENTER_LEFT);

    track.getChildren().add(fill);

    return track;
  }

  private HBox createSectionHeading(String title, ActionButton action) {

    var label = Ui.sectionTitle(title);

    label.setMinWidth(0);

    HBox.setHgrow(label, Priority.ALWAYS);

    var heading = new HBox(Theme.SPACE_4, label, action);

    heading.setAlignment(Pos.CENTER_LEFT);

    return heading;
  }

  private ActionButton action(String title, ActionButton.Variant variant, Route route) {

    return new ActionButton(title, variant, () -> navigate(route));
  }

  private void navigate(Route route) {

    if (!route.isAccessibleBy(session.role())) {

      throw new IllegalArgumentException("Route is not accessible: " + route);
    }

    onNavigate.accept(route);
  }
}
