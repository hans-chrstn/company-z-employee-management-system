package com.companyz.ems.ui.view;

import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.component.StatCard;
import com.companyz.ems.ui.model.PayrollRow;
import com.companyz.ems.ui.theme.Theme;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public final class PayHistoryView extends VBox {

  private final int employeeId;
  private final List<PayrollRow> payroll;

  private final TableView<PayrollRow> table = new TableView<>();

  private final NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);

  public PayHistoryView(int employeeId, List<PayrollRow> payroll) {
    if (employeeId <= 0) {
      throw new IllegalArgumentException("Invalid employee ID.");
    }

    this.employeeId = employeeId;

    this.payroll = List.copyOf(Objects.requireNonNull(payroll));

    if (this.payroll.stream().anyMatch(statement -> statement.employeeId() != employeeId)) {
      throw new IllegalArgumentException("Payroll records do not belong to this session.");
    }

    setSpacing(24);
    setFillWidth(true);

    getChildren()
        .addAll(
            new PageHeader(
                "Pay statement history",
                "Review your historical earnings, " + "payroll deductions and net pay."),
            createStatistics(),
            createStatementsSection());
  }

  private HBox createStatistics() {
    var grossEarnings =
        payroll.stream().map(PayrollRow::earnings).reduce(BigDecimal.ZERO, BigDecimal::add);

    var deductions =
        payroll.stream().map(PayrollRow::totalDeductions).reduce(BigDecimal.ZERO, BigDecimal::add);

    var netPay = payroll.stream().map(PayrollRow::netPay).reduce(BigDecimal.ZERO, BigDecimal::add);

    var statistics =
        new HBox(
            16,
            new StatCard(
                "Total gross earnings", currency.format(grossEarnings), "All available statements"),
            new StatCard(
                "Total deductions", currency.format(deductions), "Taxes and other deductions"),
            new StatCard("Total net pay", currency.format(netPay), "Earnings after deductions"));

    for (var card : statistics.getChildren()) {
      HBox.setHgrow(card, Priority.ALWAYS);
    }

    return statistics;
  }

  private VBox createStatementsSection() {
    var section = createSurface();

    var spacer = new Region();

    HBox.setHgrow(spacer, Priority.ALWAYS);

    var count = new Label(payroll.size() + " statement(s)");

    count.setStyle(
        """
        -fx-font-size: 13px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    var heading = new HBox(12, createSectionTitle("Your pay statements"), spacer, count);

    heading.setAlignment(Pos.CENTER_LEFT);

    configureTable();

    var notice =
        new Label(
            "Demonstration payroll records for employee #"
                + employeeId
                + ". Not connected to MySQL.");

    notice.setWrapText(true);

    notice.setStyle(
        """
        -fx-font-size: 12px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    section.getChildren().addAll(heading, table, createActions(), notice);

    return section;
  }

  private void configureTable() {
    table.getColumns().add(createColumn("Statement ID", PayrollRow::payId, 100));

    table.getColumns().add(createColumn("Pay date", PayrollRow::payDate, 130));

    table.getColumns().add(createMoneyColumn("Gross earnings", PayrollRow::earnings));

    table.getColumns().add(createMoneyColumn("Deductions", PayrollRow::totalDeductions));

    table.getColumns().add(createMoneyColumn("Net pay", PayrollRow::netPay));

    var sortedPayroll =
        payroll.stream()
            .sorted(
                Comparator.comparing(PayrollRow::payDate)
                    .reversed()
                    .thenComparing(Comparator.comparingInt(PayrollRow::payId).reversed()))
            .toList();

    table.getItems().setAll(sortedPayroll);

    // Maintain newest-first ordering.
    for (var column : table.getColumns()) {
      column.setSortable(false);
    }

    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

    table.setPrefHeight(340);
    table.setMinHeight(220);
    table.setFixedCellSize(38);

    table.setPlaceholder(new Label("No pay statements are available."));

    table.setStyle(
        """
        -fx-background-color: %s;
        -fx-border-color: %s;
        -fx-border-radius: 6px;
        """
            .formatted(Theme.SURFACE, Theme.BORDER));

    table.setRowFactory(view -> {
      var row = new TableRow<PayrollRow>();

      row.setOnMouseClicked(event -> {
        if (event.getClickCount() == 2 && !row.isEmpty()) {
          showStatement(row.getItem());
        }
      });

      return row;
    });
  }

  private HBox createActions() {
    var view =
        new ActionButton(
            "View statement", ActionButton.Variant.PRIMARY, this::viewSelectedStatement);

    view.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());

    var actions = new HBox(12, view);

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

    var dialog = new Alert(Alert.AlertType.INFORMATION);

    dialog.initOwner(getScene().getWindow());

    dialog.setTitle("Pay statement");

    dialog.setHeaderText("Pay statement #" + statement.payId() + " — " + statement.payDate());

    dialog.setContentText(
        """
        Employee ID: %d
        Pay date: %s

        EARNINGS
        Gross earnings: %s

        DEDUCTIONS
        Federal income tax: %s
        Medicare: %s
        Social Security: %s
        State income tax: %s
        Retirement contributions: %s
        Healthcare: %s

        Total deductions: %s

        NET PAY: %s

        Demonstration pay statement.
        """
            .formatted(
                statement.employeeId(),
                statement.payDate(),
                currency.format(statement.earnings()),
                currency.format(statement.federalTax()),
                currency.format(statement.medicare()),
                currency.format(statement.socialSecurity()),
                currency.format(statement.stateTax()),
                currency.format(statement.retirement()),
                currency.format(statement.healthCare()),
                currency.format(statement.totalDeductions()),
                currency.format(statement.netPay())));

    dialog.getDialogPane().setMinWidth(460);

    dialog.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);

    dialog.showAndWait();
  }

  private <T> TableColumn<PayrollRow, T> createColumn(
      String title, Function<PayrollRow, T> value, double preferredWidth) {
    var column = new TableColumn<PayrollRow, T>(title);

    column.setPrefWidth(preferredWidth);

    column.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(value.apply(data.getValue())));

    return column;
  }

  private TableColumn<PayrollRow, BigDecimal> createMoneyColumn(
      String title, Function<PayrollRow, BigDecimal> value) {
    var column = createColumn(title, value, 150);

    column.setCellFactory(tableColumn ->
        new TableCell<PayrollRow, BigDecimal>() {

          @Override
          protected void updateItem(BigDecimal amount, boolean empty) {
            super.updateItem(amount, empty);

            setText(empty || amount == null ? null : currency.format(amount));

            setAlignment(Pos.CENTER_RIGHT);
          }
        });

    return column;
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
