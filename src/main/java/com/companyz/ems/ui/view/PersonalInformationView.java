package com.companyz.ems.ui.view;

import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.theme.Theme;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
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

  private final Label feedback = new Label();

  private final VBox results = new VBox(20);

  public PersonalInformationView(int authenticatedEmployeeId, Optional<EmployeeRow> ownEmployee) {
    if (authenticatedEmployeeId <= 0) {
      throw new IllegalArgumentException("Invalid authenticated employee ID.");
    }

    this.authenticatedEmployeeId = authenticatedEmployeeId;

    this.ownEmployee = Objects.requireNonNull(ownEmployee);

    if (ownEmployee.isPresent() && ownEmployee.get().id() != authenticatedEmployeeId) {
      throw new IllegalArgumentException("Employee record does not belong to this session.");
    }

    setSpacing(24);
    setFillWidth(true);

    configureFeedback();

    getChildren()
        .addAll(
            new PageHeader("Personal information", "Search and view your own employee record."),
            createSearchSection(),
            results);

    clearResults();
  }

  private VBox createSearchSection() {
    var section = createSurface();

    criterion.getItems().setAll(SearchCriterion.values());

    criterion.setValue(SearchCriterion.EMPLOYEE_ID);

    criterion.setPrefWidth(160);
    criterion.setPrefHeight(42);

    criterion
        .valueProperty()
        .addListener((observable, previous, current) -> {
          searchField.clear();
          updateSearchPrompt();
          clearResults();
        });

    searchField.setPrefHeight(42);

    searchField.setOnAction(event -> search());

    searchField.textProperty().addListener((observable, previous, current) -> clearResults());

    updateSearchPrompt();

    HBox.setHgrow(searchField, Priority.ALWAYS);

    var search = new ActionButton("Search", ActionButton.Variant.PRIMARY, this::search);

    var clear = new ActionButton("Clear", ActionButton.Variant.SECONDARY, this::reset);

    var controls = new HBox(12, criterion, searchField, search, clear);

    controls.setAlignment(Pos.CENTER_LEFT);

    var notice =
        new Label(
            "You may only access information associated "
                + "with your signed-in employee account.");

    notice.setWrapText(true);

    notice.setStyle(
        """
        -fx-font-size: 12px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    section
        .getChildren()
        .addAll(createSectionTitle("Personal record lookup"), controls, notice, feedback);

    return section;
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
      showFeedback("Enter a search value.", true);

      return;
    }

    try {
      switch (criterion.getValue()) {
        case EMPLOYEE_ID -> searchById(query);
        case NAME -> searchByName(query);
        case DATE_OF_BIRTH -> searchByDateOfBirth(query);
        case SSN -> searchBySsn(query);
      }
    } catch (NumberFormatException exception) {
      showFeedback("Employee ID must be a valid integer.", true);
    } catch (DateTimeParseException exception) {
      showFeedback("Use a valid date in YYYY-MM-DD format.", true);
    }
  }

  private void searchById(String query) {
    int id = Integer.parseInt(query);

    if (id <= 0) {
      showFeedback("Employee ID must be positive.", true);

      return;
    }

    // Reject another employee's ID before
    // performing any record lookup.
    if (id != authenticatedEmployeeId) {
      showFeedback("Access denied. You may only view your own record.", true);

      return;
    }

    if (ownEmployee.isEmpty()) {
      showNotFound();
      return;
    }

    displayEmployee(ownEmployee.get());
  }

  private void searchByName(String query) {
    var normalized = query.toLowerCase(Locale.ROOT);

    var result =
        ownEmployee.filter(employee -> employee.name().toLowerCase(Locale.ROOT).equals(normalized));

    displayResult(result);
  }

  private void searchByDateOfBirth(String query) {
    var date = LocalDate.parse(query);

    var result = ownEmployee.filter(employee -> employee.dateOfBirth().equals(date));

    displayResult(result);
  }

  private void searchBySsn(String query) {
    var normalized = query.replace("-", "");

    if (!normalized.matches("\\d{9}")) {
      showFeedback("Enter a nine-digit SSN.", true);

      return;
    }

    var result = ownEmployee.filter(employee -> employee.ssn().replace("-", "").equals(normalized));

    displayResult(result);
  }

  private void displayResult(Optional<EmployeeRow> employee) {
    if (employee.isPresent()) {
      displayEmployee(employee.get());
    } else {
      showNotFound();
    }
  }

  private void showNotFound() {
    showFeedback("No matching personal employee record was found.", false);
  }

  private void displayEmployee(EmployeeRow employee) {
    var personal = createGrid();

    addDetail(personal, "Employee ID", Integer.toString(employee.id()), 0, 0);

    addDetail(personal, "Full name", employee.name(), 1, 0);

    addDetail(personal, "Date of birth", employee.dateOfBirth().toString(), 0, 1);

    addDetail(personal, "Social Security number", employee.maskedSsn(), 1, 1);

    var employment = createGrid();

    addDetail(employment, "Division", employee.division(), 0, 0);

    addDetail(employment, "Job title", employee.jobTitle(), 1, 0);

    addDetail(employment, "Hire date", employee.hireDate().toString(), 0, 1);

    var contact = createGrid();

    addDetail(contact, "Email address", employee.email(), 0, 0);

    addDetail(contact, "Mobile / phone", employee.phone(), 1, 0);

    addDetail(contact, "Street address", employee.street(), 0, 1);

    addDetail(contact, "City", employee.city(), 1, 1);

    addDetail(contact, "State", employee.state(), 0, 2);

    addDetail(contact, "ZIP code", employee.zip(), 1, 2);

    var emergency = createGrid();

    addDetail(emergency, "Emergency contact name", employee.emergencyContactName(), 0, 0);

    addDetail(emergency, "Emergency contact phone", employee.emergencyContactPhone(), 1, 0);

    var profile = createSurface();

    profile
        .getChildren()
        .addAll(
            new PageHeader(employee.name(), employee.jobTitle() + " · " + employee.division()),
            new Label("Read-only employee record"));

    results
        .getChildren()
        .setAll(
            profile,
            createSection("Personal details", personal),
            createSection("Employment information", employment),
            createSection("Contact and address", contact),
            createSection("Emergency contact", emergency));

    showFeedback("Your employee record was found.", false);
  }

  private GridPane createGrid() {
    var grid = new GridPane();

    grid.setHgap(24);
    grid.setVgap(24);

    for (int index = 0; index < 2; index++) {
      var column = new ColumnConstraints();

      column.setPercentWidth(50);
      column.setHgrow(Priority.ALWAYS);

      grid.getColumnConstraints().add(column);
    }

    return grid;
  }

  private void addDetail(GridPane grid, String title, String value, int column, int row) {
    var titleLabel = new Label(title);

    titleLabel.setStyle(
        """
        -fx-font-size: 12px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    var valueLabel = new Label(value);

    valueLabel.setWrapText(true);

    valueLabel.setStyle(
        """
        -fx-font-size: 15px;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_PRIMARY));

    var detail = new VBox(6, titleLabel, valueLabel);

    grid.add(detail, column, row);
  }

  private VBox createSection(String title, GridPane content) {
    var section = createSurface();

    section.getChildren().addAll(createSectionTitle(title), content);

    return section;
  }

  private void reset() {
    searchField.clear();
    clearResults();
  }

  private void clearResults() {
    feedback.setVisible(false);
    feedback.setManaged(false);

    var placeholder = createSurface();

    var label =
        new Label(
            "Search using your employee ID, name, "
                + "date of birth or SSN to view your information.");

    label.setWrapText(true);

    label.setStyle(
        """
        -fx-font-size: 14px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    placeholder.getChildren().add(label);

    results.getChildren().setAll(placeholder);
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

    feedback.setVisible(true);
    feedback.setManaged(true);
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
