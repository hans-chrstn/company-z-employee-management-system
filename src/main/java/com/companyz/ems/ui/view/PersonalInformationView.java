package com.companyz.ems.ui.view;

import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.FormField;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.component.Ui;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.theme.Theme;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import java.util.Optional;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public final class PersonalInformationView extends VBox {

  private enum SearchCriterion {
    EMPLOYEE_ID("Employee ID"),
    NAME("Name"),
    DATE_OF_BIRTH("Date of birth"),
    SSN("SSN");

    private final String title;

    SearchCriterion(String title) {
      this.title = title;
    }

    @Override
    public String toString() {
      return title;
    }
  }

  private final int authenticatedEmployeeId;
  private final Optional<EmployeeRow> ownEmployee;

  private final ComboBox<SearchCriterion> criterion = new ComboBox<>();

  private final TextField searchField = new TextField();

  private final FormField queryField = new FormField("Search value", searchField);

  private final Label feedback = Ui.body("");

  private final VBox results = new VBox(Theme.SPACE_6);

  public PersonalInformationView(int authenticatedEmployeeId, Optional<EmployeeRow> ownEmployee) {

    if (authenticatedEmployeeId <= 0) {

      throw new IllegalArgumentException("Invalid authenticated employee ID.");
    }

    this.authenticatedEmployeeId = authenticatedEmployeeId;
    this.ownEmployee = Objects.requireNonNull(ownEmployee);

    if (ownEmployee.isPresent() && ownEmployee.get().id() != authenticatedEmployeeId) {

      throw new IllegalArgumentException("Employee record does not belong to this session.");
    }

    setSpacing(Theme.SPACE_6);
    setFillWidth(true);

    configureSearch();

    getChildren()
        .addAll(
            new PageHeader("Personal information", "Search and view your own employee record."),
            createSearchSection(),
            Ui.divider(),
            results);

    configureListeners();
    clearResults();
  }

  private void configureSearch() {

    criterion.getItems().setAll(SearchCriterion.values());

    criterion.setValue(SearchCriterion.EMPLOYEE_ID);
    criterion.setPrefWidth(155);

    searchField.setOnAction(event -> search());

    queryField.setMinWidth(100);
    queryField.setPrefWidth(220);

    updateSearchPrompt();
  }

  private VBox createSearchSection() {

    var criterionField = new FormField("Search by", criterion);

    criterionField.setPrefWidth(155);

    HBox.setHgrow(queryField, Priority.ALWAYS);

    var search = new ActionButton("Search", ActionButton.Variant.PRIMARY, this::search);

    var clear = new ActionButton("Clear", ActionButton.Variant.SECONDARY, this::reset);

    var buttons = new HBox(Theme.SPACE_2, search, clear);

    buttons.setAlignment(Pos.CENTER_LEFT);

    var buttonGroup =
        new VBox(Theme.SPACE_2, Ui.label("", Theme.FONT_LABEL, Theme.TEXT_PRIMARY, true), buttons);

    var controls = new HBox(Theme.SPACE_3, criterionField, queryField, buttonGroup);

    controls.setAlignment(Pos.TOP_LEFT);

    return new VBox(
        Theme.SPACE_3,
        controls,
        Ui.caption("You can only access your own employee record."),
        feedback);
  }

  private void configureListeners() {

    criterion
        .valueProperty()
        .addListener((observable, previous, current) -> {
          searchField.clear();

          updateSearchPrompt();

          clearResults();
        });

    searchField.textProperty().addListener((observable, previous, current) -> clearResults());
  }

  private void updateSearchPrompt() {

    searchField.setPromptText(
        switch (criterion.getValue()) {
          case EMPLOYEE_ID -> "Enter your employee ID";
          case NAME -> "Enter your full name";
          case DATE_OF_BIRTH -> "YYYY-MM-DD";
          case SSN -> "XXX-XX-XXXX";
        });
  }

  private void search() {

    clearResults();

    var query = searchField.getText().strip();

    if (query.isEmpty()) {

      showInvalid("Enter a search value.");

      return;
    }

    try {

      switch (criterion.getValue()) {
        case EMPLOYEE_ID -> searchById(query);

        case NAME ->
            displayResult(ownEmployee.filter(employee -> employee.name().equalsIgnoreCase(query)));

        case DATE_OF_BIRTH -> {
          var birthDate = LocalDate.parse(query);

          displayResult(ownEmployee.filter(employee -> birthDate.equals(employee.dateOfBirth())));
        }

        case SSN -> searchBySsn(query);
      }

    } catch (NumberFormatException exception) {

      showInvalid("Employee ID must be a valid integer.");

    } catch (DateTimeParseException exception) {

      showInvalid("Use a valid date in YYYY-MM-DD format.");
    }
  }

  private void searchById(String query) {

    int id = Integer.parseInt(query);

    if (id <= 0) {

      showInvalid("Employee ID must be positive.");

      return;
    }

    if (id != authenticatedEmployeeId) {

      showFeedback("Access denied. You may only view your own record.", Theme.ERROR);

      return;
    }

    displayResult(ownEmployee);
  }

  private void searchBySsn(String query) {

    var normalized = query.replace("-", "");

    if (!normalized.matches("\\d{9}")) {

      showInvalid("Enter a nine-digit SSN.");

      return;
    }

    var result = ownEmployee.filter(employee -> employee.ssn().replace("-", "").equals(normalized));

    searchField.clear();

    displayResult(result);
  }

  private void displayResult(Optional<EmployeeRow> employee) {

    if (employee.isEmpty()) {

      showFeedback("No matching personal employee record was found.", Theme.TEXT_SECONDARY);

      return;
    }

    displayEmployee(employee.get());
  }

  private void displayEmployee(EmployeeRow employee) {

    if (employee.id() != authenticatedEmployeeId) {

      throw new IllegalArgumentException("Access denied.");
    }

    var personal = Ui.detailGrid();

    Ui.addDetail(personal, "Employee ID", Integer.toString(employee.id()), 0, 0);

    Ui.addDetail(personal, "Full name", employee.name(), 1, 0);

    Ui.addDetail(
        personal, "Date of birth", Objects.toString(employee.dateOfBirth(), "Not recorded"), 0, 1);

    Ui.addDetail(personal, "Social Security number", employee.maskedSsn(), 1, 1);

    var employment = Ui.detailGrid();

    Ui.addDetail(employment, "Division", employee.division(), 0, 0);

    Ui.addDetail(employment, "Job title", employee.jobTitle(), 1, 0);

    Ui.addDetail(
        employment, "Hire date", Objects.toString(employee.hireDate(), "Not recorded"), 0, 1);

    var contact = Ui.detailGrid();

    Ui.addDetail(contact, "Email address", employee.email(), 0, 0);

    Ui.addDetail(contact, "Phone number", employee.phone(), 1, 0);

    Ui.addDetail(contact, "Street address", employee.street(), 0, 1);

    Ui.addDetail(contact, "City", employee.city(), 1, 1);

    Ui.addDetail(contact, "State", employee.state(), 0, 2);

    Ui.addDetail(contact, "ZIP code", employee.zip(), 1, 2);

    var emergency = Ui.detailGrid();

    Ui.addDetail(emergency, "Emergency contact name", employee.emergencyContactName(), 0, 0);

    Ui.addDetail(emergency, "Emergency contact phone", employee.emergencyContactPhone(), 1, 0);

    results
        .getChildren()
        .setAll(
            new PageHeader(employee.name(), employee.jobTitle() + " · " + employee.division()),
            Ui.caption("Read-only employee record"),
            Ui.divider(),
            section("Personal details", personal),
            Ui.divider(),
            section("Employment information", employment),
            Ui.divider(),
            section("Contact and address", contact),
            Ui.divider(),
            section("Emergency contact", emergency));

    if (criterion.getValue() == SearchCriterion.SSN) {

      searchField.deselect();
    }
  }

  private VBox section(String title, GridPane grid) {

    return new VBox(Theme.SPACE_4, Ui.sectionTitle(title), grid);
  }

  private void showInvalid(String message) {

    queryField.setError(message);

    searchField.requestFocus();
  }

  private void showFeedback(String message, String color) {

    feedback.setText(message);

    feedback.setStyle(
        """
        -fx-font-size: %dpx;
        -fx-text-fill: %s;
        """
            .formatted(Theme.FONT_LABEL, color));

    feedback.setManaged(true);
    feedback.setVisible(true);
  }

  private void reset() {

    searchField.clear();

    clearResults();
  }

  private void clearResults() {

    queryField.clearError();

    feedback.setText("");
    feedback.setVisible(false);
    feedback.setManaged(false);

    results
        .getChildren()
        .setAll(
            Ui.body(
                "Search by employee ID, name, date of birth or SSN "
                    + "to view your information."));
  }
}
