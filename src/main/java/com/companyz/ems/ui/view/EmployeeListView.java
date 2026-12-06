package com.companyz.ems.ui.view;

import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.component.Ui;
import com.companyz.ems.ui.icon.Icon;
import com.companyz.ems.ui.icon.IconView;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.navigation.Route;
import com.companyz.ems.ui.theme.Theme;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javafx.beans.binding.Bindings;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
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

  private static final PseudoClass INVALID = PseudoClass.getPseudoClass("invalid");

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

    setSpacing(Theme.SPACE_5);

    setFillWidth(true);

    configureFeedback();

    configureTable();

    getChildren().addAll(createPageHeading(), createSearchSection(), createTableSection());
  }

  private HBox createPageHeading() {

    var heading = new PageHeader("Employees", "Find and manage employee records.");

    heading.setMinWidth(0);

    HBox.setHgrow(heading, Priority.ALWAYS);

    var add =
        new ActionButton(
            "Add employee",
            ActionButton.Variant.PRIMARY,
            () -> onNavigate.accept(Route.ADD_EMPLOYEE));

    add.setGraphic(new IconView(Icon.PLUS, Theme.TEXT_ON_PRIMARY));

    add.setGraphicTextGap(Theme.SPACE_2);

    var container = new HBox(Theme.SPACE_4, heading, add);

    container.setAlignment(Pos.CENTER_LEFT);

    return container;
  }

  private VBox createSearchSection() {

    criterion.getItems().setAll(SearchCriterion.values());

    criterion.setValue(SearchCriterion.NAME);

    criterion.setMinWidth(142);
    criterion.setPrefWidth(150);

    criterion.setMinHeight(Theme.CONTROL_HEIGHT);
    criterion.setPrefHeight(Theme.CONTROL_HEIGHT);

    criterion.setAccessibleText("Employee search criterion");

    searchField.setMinWidth(100);

    searchField.setMinHeight(Theme.CONTROL_HEIGHT);
    searchField.setPrefHeight(Theme.CONTROL_HEIGHT);

    searchField.setAccessibleText("Employee search value");

    searchField.setOnAction(event -> search());

    HBox.setHgrow(searchField, Priority.ALWAYS);

    updateSearchPrompt();

    criterion
        .valueProperty()
        .addListener((observable, previous, current) -> {
          clearSearch();

          updateSearchPrompt();
        });

    searchField
        .textProperty()
        .addListener((observable, previous, current) -> {
          table.getSelectionModel().clearSelection();

          hideFeedback();
        });

    var search = new ActionButton("Search", ActionButton.Variant.SECONDARY, this::search);

    search.setGraphic(new IconView(Icon.SEARCH, Theme.TEXT_SECONDARY));

    search.setGraphicTextGap(Theme.SPACE_2);

    var clear = new ActionButton("Clear", ActionButton.Variant.SECONDARY, this::clearSearch);

    var controls = new HBox(Theme.SPACE_2, criterion, searchField, search, clear);

    controls.setAlignment(Pos.CENTER_LEFT);

    return new VBox(Theme.SPACE_2, controls, feedback);
  }

  private VBox createTableSection() {

    var count = Ui.caption("");

    count
        .textProperty()
        .bind(
            Bindings.createStringBinding(
                () -> "%d of %d employees".formatted(filteredEmployees.size(), employees.size()),
                filteredEmployees,
                employees));

    var section = new VBox(Theme.SPACE_3, count, table, createTableActions());

    section.setFillWidth(true);

    return section;
  }

  private void configureTable() {

    table.getColumns().add(Ui.column("ID", EmployeeRow::id, 70));

    table.getColumns().add(Ui.column("Employee name", EmployeeRow::name, 170));

    table.getColumns().add(Ui.column("Division", EmployeeRow::division, 150));

    table.getColumns().add(Ui.column("Job title", EmployeeRow::jobTitle, 180));

    table.getColumns().add(Ui.column("Hire date", EmployeeRow::hireDate, 125));

    var sortedEmployees = new SortedList<>(filteredEmployees);

    sortedEmployees.comparatorProperty().bind(table.comparatorProperty());

    table.setItems(sortedEmployees);

    Ui.configureTable(table, "No employees found. Change your search or clear the filters.");

    table
        .prefHeightProperty()
        .bind(
            Bindings.createDoubleBinding(
                () ->
                    44.0
                        + Math.max(4, Math.min(10, filteredEmployees.size()))
                            * Theme.TABLE_ROW_HEIGHT,
                filteredEmployees));

    table.setRowFactory(view -> {
      var row = new TableRow<EmployeeRow>();

      row.setOnMouseClicked(event -> {
        if (event.getButton() == MouseButton.PRIMARY
            && event.getClickCount() == 2
            && !row.isEmpty()) {

          table.getSelectionModel().select(row.getItem());

          viewEmployee();
        }
      });

      return row;
    });

    table.setOnKeyPressed(event -> {
      if (event.getCode() == KeyCode.ENTER && selectedEmployee() != null) {

        viewEmployee();

        event.consume();
      }
    });
  }

  private VBox createTableActions() {

    var view = new ActionButton("View details", ActionButton.Variant.SECONDARY, this::viewEmployee);

    var edit =
        new ActionButton("Edit employee", ActionButton.Variant.SECONDARY, this::editEmployee);

    var delete =
        new ActionButton("Delete employee", ActionButton.Variant.DANGER, this::deleteEmployee);

    var selection = table.getSelectionModel().selectedItemProperty();

    var noSelection = selection.isNull();

    view.disableProperty().bind(noSelection);

    edit.disableProperty().bind(noSelection);

    delete.disableProperty().bind(noSelection);

    var selectionLabel = Ui.caption("");

    selectionLabel
        .textProperty()
        .bind(
            Bindings.createStringBinding(
                () -> {
                  var employee = selection.get();

                  if (employee == null) {

                    return "Select an employee to view available actions.";
                  }

                  return "Selected: " + employee.name();
                },
                selection));

    var actions = new FlowPane(Theme.SPACE_2, Theme.SPACE_2);

    actions.setAlignment(Pos.CENTER_LEFT);

    actions.getChildren().addAll(view, edit, delete);

    return new VBox(Theme.SPACE_2, selectionLabel, actions);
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

      Predicate<EmployeeRow> predicate =
          switch (criterion.getValue()) {
            case NAME -> {
              var normalized = query.toLowerCase(Locale.ROOT);

              yield employee -> employee.name().toLowerCase(Locale.ROOT).contains(normalized);
            }

            case DATE_OF_BIRTH -> {
              var date = LocalDate.parse(query);

              yield employee -> employee.dateOfBirth().equals(date);
            }

            case SSN -> {
              var normalized = query.replace("-", "");

              if (!normalized.matches("\\d{9}")) {

                throw new IllegalArgumentException("Enter a nine-digit SSN.");
              }

              yield employee -> employee.ssn().replace("-", "").equals(normalized);
            }

            case EMPLOYEE_ID -> {
              int id = Integer.parseInt(query);

              if (id <= 0) {

                throw new IllegalArgumentException("Employee ID must be positive.");
              }

              yield employee -> employee.id() == id;
            }
          };

      filteredEmployees.setPredicate(predicate);

    } catch (DateTimeParseException exception) {

      showInvalidSearch("Use a valid date in YYYY-MM-DD format.");

      return;

    } catch (NumberFormatException exception) {

      showInvalidSearch("Employee ID must be a valid integer.");

      return;

    } catch (IllegalArgumentException exception) {

      showInvalidSearch(exception.getMessage());

      return;
    }

    if (filteredEmployees.isEmpty()) {

      showFeedback("No matching employees found.", Theme.TEXT_SECONDARY);
    }
  }

  private void showInvalidSearch(String message) {

    filteredEmployees.setPredicate(employee -> false);

    searchField.pseudoClassStateChanged(INVALID, true);

    showFeedback(message, Theme.ERROR);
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

    var dialog = new Dialog<ButtonType>();

    dialog.initOwner(getScene().getWindow());

    dialog.setTitle("Employee details");

    dialog.setResizable(true);

    var pane = dialog.getDialogPane();

    Ui.configureDialog(pane);

    pane.getButtonTypes().add(ButtonType.CLOSE);

    var personal = createDetailsGrid();

    addDetail(personal, 0, "Employee ID", Integer.toString(employee.id()));

    addDetail(personal, 1, "Date of birth", employee.dateOfBirth().toString());

    addDetail(personal, 2, "SSN", employee.maskedSsn());

    var employment = createDetailsGrid();

    addDetail(employment, 0, "Division", employee.division());

    addDetail(employment, 1, "Job title", employee.jobTitle());

    addDetail(employment, 2, "Hire date", employee.hireDate().toString());

    addDetail(employment, 3, "Annual salary", Ui.money(employee.salary()));

    var contact = createDetailsGrid();

    addDetail(contact, 0, "Email", employee.email());

    addDetail(contact, 1, "Phone", employee.phone());

    addDetail(
        contact,
        2,
        "Address",
        "%s%n%s, %s %s"
            .formatted(employee.street(), employee.city(), employee.state(), employee.zip()));

    var emergency = createDetailsGrid();

    addDetail(emergency, 0, "Contact name", employee.emergencyContactName());

    addDetail(emergency, 1, "Contact phone", employee.emergencyContactPhone());

    var content =
        new VBox(
            Theme.SPACE_4,
            new PageHeader(employee.name(), employee.jobTitle() + " — " + employee.division()),
            Ui.divider(),
            Ui.sectionTitle("Personal information"),
            personal,
            Ui.divider(),
            Ui.sectionTitle("Employment"),
            employment,
            Ui.divider(),
            Ui.sectionTitle("Contact and address"),
            contact,
            Ui.divider(),
            Ui.sectionTitle("Emergency contact"),
            emergency);

    content.setPadding(new Insets(0, Theme.SPACE_3, Theme.SPACE_3, 0));

    var scroll = new ScrollPane(content);

    scroll.setFitToWidth(true);

    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

    scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

    scroll.setPrefViewportWidth(500);
    scroll.setPrefViewportHeight(380);

    pane.setContent(scroll);

    pane.setPrefWidth(550);

    dialog.showAndWait();
  }

  private GridPane createDetailsGrid() {

    var grid = new GridPane();

    grid.setHgap(Theme.SPACE_4);
    grid.setVgap(Theme.SPACE_3);

    var names = new ColumnConstraints();

    names.setPercentWidth(35);

    var values = new ColumnConstraints();

    values.setPercentWidth(65);

    values.setHgrow(Priority.ALWAYS);

    grid.getColumnConstraints().addAll(names, values);

    return grid;
  }

  private void addDetail(GridPane grid, int row, String title, String value) {

    var name = Ui.body(title);

    var detail = Ui.label(value, Theme.FONT_BODY, Theme.TEXT_PRIMARY, false);

    grid.add(name, 0, row);

    grid.add(detail, 1, row);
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

    var confirm = new ButtonType("Delete employee", ButtonBar.ButtonData.OK_DONE);

    var dialog = new Alert(Alert.AlertType.CONFIRMATION, "", confirm, ButtonType.CANCEL);

    dialog.initOwner(getScene().getWindow());

    dialog.setTitle("Delete employee");

    dialog.setHeaderText(null);

    dialog.setGraphic(null);

    var pane = dialog.getDialogPane();

    Ui.configureDialog(pane);

    var content =
        new VBox(
            Theme.SPACE_3,
            Ui.sectionTitle("Delete " + employee.name() + "?"),
            Ui.body("Employee #" + employee.id()),
            Ui.body(
                "This removes the employee from the current demonstration records. Historical"
                    + " payroll statements will remain unchanged."));

    pane.setContent(content);

    pane.setPrefWidth(450);

    var deleteButton = (Button) pane.lookupButton(confirm);

    deleteButton.getStyleClass().add("action-danger");

    deleteButton.setDefaultButton(false);

    var cancelButton = (Button) pane.lookupButton(ButtonType.CANCEL);

    cancelButton.setDefaultButton(true);

    dialog.setOnShown(event -> cancelButton.requestFocus());

    dialog
        .showAndWait()
        .ifPresent(result -> {
          if (result == confirm && employees.remove(employee)) {

            table.getSelectionModel().clearSelection();

            showFeedback(
                employee.name() + " was removed from the employee records.", Theme.SUCCESS);
          }
        });
  }

  private void configureFeedback() {

    feedback.setWrapText(true);

    feedback.setMinHeight(20);

    feedback.setMaxWidth(Double.MAX_VALUE);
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

  private void hideFeedback() {

    feedback.setText("");

    searchField.pseudoClassStateChanged(INVALID, false);
  }
}
