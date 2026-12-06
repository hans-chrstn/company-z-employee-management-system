package com.companyz.ems.ui.view;

import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.component.Ui;
import com.companyz.ems.ui.model.PayrollRow;
import com.companyz.ems.ui.theme.Theme;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public final class PayHistoryView extends VBox {

  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("MMMM d, uuuu", Locale.US);

  private final int employeeId;
  private final List<PayrollRow> payroll;

  private final TableView<PayrollRow> table = new TableView<>();

  public PayHistoryView(int employeeId, List<PayrollRow> payroll) {

    if (employeeId <= 0) {
      throw new IllegalArgumentException("Invalid employee ID.");
    }

    this.employeeId = employeeId;

    this.payroll = List.copyOf(Objects.requireNonNull(payroll));

    if (this.payroll.stream().anyMatch(statement -> statement.employeeId() != employeeId)) {

      throw new IllegalArgumentException("Payroll records do not belong to this session.");
    }

    setSpacing(Theme.SPACE_6);
    setFillWidth(true);

    configureTable();

    getChildren()
        .addAll(
            new PageHeader("Pay history", "Review your earnings, deductions and pay statements."),
            createSummary(),
            Ui.divider(),
            createStatementsSection());
  }

  private VBox createSummary() {
    var summary = new FlowPane(Theme.SPACE_8, Theme.SPACE_4);

    summary
        .getChildren()
        .addAll(
            metric("Total net pay", sum(PayrollRow::netPay), 32),
            metric("Gross earnings", sum(PayrollRow::earnings), 24),
            metric("Total deductions", sum(PayrollRow::totalDeductions), 24));

    return new VBox(Theme.SPACE_3, Ui.caption("All available pay statements"), summary);
  }

  private VBox metric(String title, BigDecimal value, int size) {

    return new VBox(
        Theme.SPACE_1,
        Ui.caption(title),
        Ui.label(Ui.money(value), size, Theme.TEXT_PRIMARY, true));
  }

  private BigDecimal sum(Function<PayrollRow, BigDecimal> value) {

    return payroll.stream().map(value).reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  private VBox createStatementsSection() {
    var header = Ui.sectionTitle("Pay statements");

    HBox.setHgrow(header, Priority.ALWAYS);

    var count = Ui.caption(payroll.size() + (payroll.size() == 1 ? " statement" : " statements"));

    var heading = new HBox(Theme.SPACE_3, header, count);

    heading.setAlignment(Pos.CENTER_LEFT);

    return new VBox(Theme.SPACE_3, heading, table, createActions());
  }

  private void configureTable() {
    table.getColumns().add(Ui.column("Statement ID", PayrollRow::payId, 95));

    table.getColumns().add(Ui.column("Pay date", PayrollRow::payDate, 125));

    table.getColumns().add(Ui.moneyColumn("Gross earnings", PayrollRow::earnings, 135));

    table.getColumns().add(Ui.moneyColumn("Deductions", PayrollRow::totalDeductions, 120));

    table.getColumns().add(Ui.moneyColumn("Net pay", PayrollRow::netPay, 130));

    var sortedPayroll =
        payroll.stream()
            .sorted(
                Comparator.comparing(PayrollRow::payDate)
                    .reversed()
                    .thenComparing(Comparator.comparingInt(PayrollRow::payId).reversed()))
            .toList();

    table.getItems().setAll(sortedPayroll);

    for (var column : table.getColumns()) {
      column.setSortable(false);
    }

    Ui.configureTable(table, "No pay statements are available.");

    Ui.fitTable(table, 4, 10);

    table.setRowFactory(ignored -> {
      var row = new TableRow<PayrollRow>();

      row.setOnMouseClicked(event -> {
        if (event.getButton() == MouseButton.PRIMARY
            && event.getClickCount() == 2
            && !row.isEmpty()) {

          table.getSelectionModel().select(row.getItem());

          viewSelectedStatement();
        }
      });

      return row;
    });

    table.setOnKeyPressed(event -> {
      if (event.getCode() == KeyCode.ENTER && table.getSelectionModel().getSelectedItem() != null) {

        viewSelectedStatement();

        event.consume();
      }
    });
  }

  private HBox createActions() {
    var view =
        new ActionButton(
            "View statement", ActionButton.Variant.PRIMARY, this::viewSelectedStatement);

    var selection = table.getSelectionModel().selectedItemProperty();

    view.disableProperty().bind(selection.isNull());

    var selectedDate = Ui.caption("");

    selectedDate
        .textProperty()
        .bind(
            Bindings.createStringBinding(
                () -> {
                  var statement = selection.get();

                  return statement == null
                      ? "Select a statement to view its breakdown."
                      : statement.payDate().format(DATE_FORMAT);
                },
                selection));

    selectedDate.setMinWidth(0);

    HBox.setHgrow(selectedDate, Priority.ALWAYS);

    var actions = new HBox(Theme.SPACE_3, selectedDate, view);

    actions.setAlignment(Pos.CENTER_LEFT);

    return actions;
  }

  private void viewSelectedStatement() {
    var statement = table.getSelectionModel().getSelectedItem();

    if (statement != null) {
      showStatement(statement);
    }
  }

  private void showStatement(PayrollRow statement) {
    if (statement.employeeId() != employeeId) {
      throw new IllegalArgumentException("Access denied.");
    }

    var dialog = new Dialog<ButtonType>();

    dialog.initOwner(getScene().getWindow());

    dialog.setTitle("Pay statement");
    dialog.setResizable(true);

    var pane = dialog.getDialogPane();

    Ui.configureDialog(pane);

    pane.getButtonTypes().add(ButtonType.CLOSE);

    var heading =
        new PageHeader(
            "Pay statement #" + statement.payId(),
            statement.payDate().format(DATE_FORMAT) + " · Employee #" + employeeId);

    var netPay = metric("Net pay", statement.netPay(), 36);

    var earnings =
        new VBox(
            Theme.SPACE_3,
            Ui.sectionTitle("Earnings"),
            amountRow("Gross earnings", statement.earnings(), true));

    var deductions =
        new VBox(
            Theme.SPACE_3,
            Ui.sectionTitle("Deductions"),
            amountRow("Federal income tax", statement.federalTax(), false),
            amountRow("Medicare", statement.medicare(), false),
            amountRow("Social Security", statement.socialSecurity(), false),
            amountRow("State income tax", statement.stateTax(), false),
            amountRow("Retirement contributions", statement.retirement(), false),
            amountRow("Healthcare", statement.healthCare(), false),
            Ui.divider(),
            amountRow("Total deductions", statement.totalDeductions(), true));

    var content =
        new VBox(
            Theme.SPACE_5,
            heading,
            netPay,
            Ui.divider(),
            earnings,
            Ui.divider(),
            deductions,
            Ui.divider(),
            amountRow("Net pay", statement.netPay(), true));

    content.setPadding(new Insets(0, Theme.SPACE_3, Theme.SPACE_3, 0));

    var scroll = new ScrollPane(content);

    scroll.setFitToWidth(true);

    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

    scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

    scroll.setPrefViewportWidth(440);
    scroll.setPrefViewportHeight(400);

    pane.setContent(scroll);

    pane.setPrefWidth(500);

    dialog.showAndWait();
  }

  private HBox amountRow(String title, BigDecimal amount, boolean emphasized) {

    var name =
        Ui.label(
            title,
            Theme.FONT_BODY,
            emphasized ? Theme.TEXT_PRIMARY : Theme.TEXT_SECONDARY,
            emphasized);

    name.setMinWidth(0);

    HBox.setHgrow(name, Priority.ALWAYS);

    var value = Ui.label(Ui.money(amount), Theme.FONT_BODY, Theme.TEXT_PRIMARY, emphasized);

    value.setAlignment(Pos.CENTER_RIGHT);

    var row = new HBox(Theme.SPACE_4, name, value);

    row.setAlignment(Pos.CENTER_LEFT);

    return row;
  }
}
