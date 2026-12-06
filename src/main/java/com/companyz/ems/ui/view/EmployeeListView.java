package com.companyz.ems.ui.view;

import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.navigation.Route;
import com.companyz.ems.ui.theme.Theme;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public final class EmployeeListView extends VBox {

  private enum SearchCriterion {
    NAME("Name"),
    DATE_OF_BIRTH("Date of birth"),
    SSN("SSN"),
    EMPLOYEE_ID("Employee ID");

    private final String title;

    SearchCriterion(String title) {
      this.title = title;
    }

    @Override
    public String toString() {
      return title;
    }
  }

  private final ObservableList<EmployeeRow> employees;
  private final FilteredList<EmployeeRow> filteredEmployees;

  private final Consumer<Route> onNavigate;
  private final Consumer<EmployeeRow> onEdit;

  private final TableView<EmployeeRow> table = new TableView<>();

  private final ComboBox<SearchCriterion> criterion = new ComboBox<>();

  private final TextField searchField = new TextField();

  private final Label feedback = new Label();

  public EmployeeListView(
      ObservableList<EmployeeRow> employees,
      Consumer<Route> onNavigate,
      Consumer<EmployeeRow> onEdit) {
    this.employees = Objects.requireNonNull(employees);

    this.onNavigate = Objects.requireNonNull(onNavigate);
    this.onEdit = Objects.requireNonNull(onEdit);

    filteredEmployees = new FilteredList<>(employees, employee -> true);

    setSpacing(24);
    setFillWidth(true);

    getChildren().addAll(createPageHeading(), createSearchSection(), createTableSection());
  }

  private HBox createPageHeading() {
    var heading =
        new PageHeader("Employee management", "Search, view, and manage employee records.");

    var spacer = new Region();

    HBox.setHgrow(spacer, Priority.ALWAYS);

    var add =
        new ActionButton(
            "+ Add employee",
            ActionButton.Variant.PRIMARY,
            () -> onNavigate.accept(Route.ADD_EMPLOYEE));

    var container = new HBox(16, heading, spacer, add);

    container.setAlignment(Pos.CENTER_LEFT);

    return container;
  }

  private VBox createSearchSection() {
    var section = createSurface();

    criterion.getItems().setAll(SearchCriterion.values());

    criterion.setValue(SearchCriterion.NAME);
    criterion.setPrefWidth(150);
    criterion.setPrefHeight(42);

    criterion.valueProperty().addListener((observable, oldValue, newValue) -> updateSearchPrompt());

    searchField.setPrefHeight(42);
    searchField.setOnAction(event -> search());

    updateSearchPrompt();

    HBox.setHgrow(searchField, Priority.ALWAYS);

    var search = new ActionButton("Search", ActionButton.Variant.PRIMARY, this::search);

    var clear = new ActionButton("Clear", ActionButton.Variant.SECONDARY, this::clearSearch);

    var controls = new HBox(12, criterion, searchField, search, clear);

    controls.setAlignment(Pos.CENTER_LEFT);

    feedback.setWrapText(true);
    feedback.setVisible(false);
    feedback.setManaged(false);

    section.getChildren().addAll(createSectionTitle("Search employees"), controls, feedback);

    return section;
  }

  private VBox createTableSection() {
    var section = createSurface();

    var spacer = new Region();

    HBox.setHgrow(spacer, Priority.ALWAYS);

    var count = new Label();

    count.textProperty().bind(Bindings.size(filteredEmployees).asString("%d employee(s) found"));

    count.setStyle(
        """
        -fx-font-size: 12px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    var heading = new HBox(12, createSectionTitle("Employee records"), spacer, count);

    heading.setAlignment(Pos.CENTER_LEFT);

    configureTable();

    var notice = new Label("Demonstration records — not connected to MySQL.");

    notice.setStyle(
        """
        -fx-font-size: 12px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    section.getChildren().addAll(heading, table, createTableActions(), notice);

    return section;
  }

  private void configureTable() {
    table.getColumns().add(createColumn("ID", EmployeeRow::id, 70));

    table.getColumns().add(createColumn("Employee name", EmployeeRow::name, 150));

    table.getColumns().add(createColumn("Date of birth", EmployeeRow::dateOfBirth, 115));

    table.getColumns().add(createColumn("Division", EmployeeRow::division, 140));

    table.getColumns().add(createColumn("Job title", EmployeeRow::jobTitle, 160));

    var sortedEmployees = new SortedList<>(filteredEmployees);

    sortedEmployees.comparatorProperty().bind(table.comparatorProperty());

    table.setItems(sortedEmployees);

    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

    table.setPlaceholder(new Label("No employees found."));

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

    table.setRowFactory(view -> {
      var row = new TableRow<EmployeeRow>();

      row.setOnMouseClicked(event -> {
        if (event.getClickCount() == 2 && !row.isEmpty()) {
          table.getSelectionModel().select(row.getItem());
          viewEmployee();
        }
      });

      return row;
    });
  }

  private <T> TableColumn<EmployeeRow, T> createColumn(
      String title, Function<EmployeeRow, T> value, double preferredWidth) {
    var column = new TableColumn<EmployeeRow, T>(title);

    column.setPrefWidth(preferredWidth);

    column.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(value.apply(data.getValue())));

    return column;
  }

  private FlowPane createTableActions() {
    var view = new ActionButton("View details", ActionButton.Variant.SECONDARY, this::viewEmployee);

    var edit = new ActionButton("Edit employee", ActionButton.Variant.PRIMARY, this::editEmployee);

    var delete = new Button("Delete employee");

    delete.setMinHeight(42);

    delete.setStyle(
        """
        -fx-background-color: #fee2e2;
        -fx-text-fill: %s;
        -fx-font-weight: bold;
        -fx-background-radius: 6px;
        -fx-padding: 10px 18px;
        -fx-cursor: hand;
        """
            .formatted(Theme.ERROR));

    delete.setOnAction(event -> deleteEmployee());

    var noSelection = table.getSelectionModel().selectedItemProperty().isNull();

    view.disableProperty().bind(noSelection);
    edit.disableProperty().bind(noSelection);
    delete.disableProperty().bind(noSelection);

    var actions = new FlowPane(12, 12);

    actions.getChildren().addAll(view, edit, delete);

    return actions;
  }

  private void updateSearchPrompt() {
    searchField.setPromptText(
        switch (criterion.getValue()) {
          case NAME -> "Enter employee name";
          case DATE_OF_BIRTH -> "YYYY-MM-DD";
          case SSN -> "XXX-XX-XXXX";
          case EMPLOYEE_ID -> "Enter employee ID";
        });
  }

  private void search() {
    var query = searchField.getText().strip();

    hideFeedback();
    table.getSelectionModel().clearSelection();

    if (query.isEmpty()) {
      clearSearch();
      return;
    }

    try {
      switch (criterion.getValue()) {
        case NAME -> {
          var normalized = query.toLowerCase(Locale.ROOT);

          filteredEmployees.setPredicate(
              employee -> employee.name().toLowerCase(Locale.ROOT).contains(normalized));
        }

        case DATE_OF_BIRTH -> {
          var date = LocalDate.parse(query);

          filteredEmployees.setPredicate(employee -> employee.dateOfBirth().equals(date));
        }

        case SSN -> {
          var normalized = query.replace("-", "");

          if (!normalized.matches("\\d{9}")) {
            showFeedback("Enter a nine-digit SSN.", true);
            return;
          }

          filteredEmployees.setPredicate(
              employee -> employee.ssn().replace("-", "").equals(normalized));
        }

        case EMPLOYEE_ID -> {
          int id = Integer.parseInt(query);

          if (id <= 0) {
            showFeedback("Employee ID must be positive.", true);
            return;
          }

          filteredEmployees.setPredicate(employee -> employee.id() == id);
        }
      }
    } catch (DateTimeParseException exception) {
      showFeedback("Use a valid date in YYYY-MM-DD format.", true);
      return;
    } catch (NumberFormatException exception) {
      showFeedback("Employee ID must be a valid integer.", true);
      return;
    }

    if (filteredEmployees.isEmpty()) {
      showFeedback("No matching employees found.", false);
    }
  }

  private void clearSearch() {
    searchField.clear();

    filteredEmployees.setPredicate(employee -> true);

    table.getSelectionModel().clearSelection();

    hideFeedback();
  }

  private EmployeeRow selectedEmployee() {
    return table.getSelectionModel().getSelectedItem();
  }

  private void viewEmployee() {
    var employee = selectedEmployee();

    if (employee == null) {
      return;
    }

    var currency = NumberFormat.getCurrencyInstance(Locale.US);

    var dialog = new Alert(Alert.AlertType.INFORMATION);

    dialog.initOwner(getScene().getWindow());
    dialog.setTitle("Employee details");
    dialog.setHeaderText(employee.name());

    dialog.setContentText(
        """
        Employee ID: %d
        Date of birth: %s
        SSN: %s
        Email: %s
        Phone: %s

        Hire date: %s
        Division: %s
        Job title: %s
        Annual salary: %s

        Address:
        %s
        %s, %s %s

        Emergency contact:
        %s
        %s
        """
            .formatted(
                employee.id(),
                employee.dateOfBirth(),
                employee.maskedSsn(),
                employee.email(),
                employee.phone(),
                employee.hireDate(),
                employee.division(),
                employee.jobTitle(),
                currency.format(employee.salary()),
                employee.street(),
                employee.city(),
                employee.state(),
                employee.zip(),
                employee.emergencyContactName(),
                employee.emergencyContactPhone()));

    dialog.getDialogPane().setMinWidth(460);

    dialog.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);

    dialog.showAndWait();
  }

  private void editEmployee() {
    var employee = selectedEmployee();

    if (employee != null) {
      onEdit.accept(employee);
    }
  }

  private void deleteEmployee() {
    var employee = selectedEmployee();

    if (employee == null) {
      return;
    }

    var confirm = new ButtonType("Delete", ButtonBar.ButtonData.OK_DONE);

    var dialog =
        new Alert(
            Alert.AlertType.CONFIRMATION,
            """
            Delete employee %d — %s?

            This only removes the demonstration record.
            """
                .formatted(employee.id(), employee.name()),
            confirm,
            ButtonType.CANCEL);

    dialog.initOwner(getScene().getWindow());

    dialog.setTitle("Delete employee");
    dialog.setHeaderText("Confirm deletion");

    dialog
        .showAndWait()
        .ifPresent(result -> {
          if (result == confirm) {
            employees.remove(employee);

            showFeedback("Demonstration employee removed.", false);
          }
        });
  }

  private void showFeedback(String message, boolean error) {
    feedback.setText(message);

    feedback.setStyle(
        """
        -fx-font-size: 13px;
        -fx-text-fill: %s;
        """
            .formatted(error ? Theme.ERROR : Theme.SUCCESS));

    feedback.setVisible(true);
    feedback.setManaged(true);
  }

  private void hideFeedback() {
    feedback.setVisible(false);
    feedback.setManaged(false);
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
