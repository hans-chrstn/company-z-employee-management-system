package com.companyz.ems.ui.view;

import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.theme.Theme;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public final class EmployeeFormView extends VBox {

  private final int employeeId;
  private final boolean editing;

  private final Consumer<EmployeeRow> onSave;
  private final Runnable onCancel;

  private final TextField firstName = new TextField();
  private final TextField lastName = new TextField();
  private final DatePicker dateOfBirth = new DatePicker();
  private final TextField ssn = new TextField();

  private final TextField email = new TextField();
  private final DatePicker hireDate = new DatePicker();
  private final TextField division = new TextField();
  private final TextField jobTitle = new TextField();
  private final TextField salary = new TextField();
  private final TextField phone = new TextField();

  private final TextField street = new TextField();
  private final TextField city = new TextField();
  private final TextField state = new TextField();
  private final TextField zip = new TextField();

  private final TextField emergencyContactName = new TextField();

  private final TextField emergencyContactPhone = new TextField();

  private final Label feedback = new Label();

  public EmployeeFormView(
      int employeeId,
      EmployeeRow existingEmployee,
      Consumer<EmployeeRow> onSave,
      Runnable onCancel) {
    this.employeeId = employeeId;
    this.editing = existingEmployee != null;

    this.onSave = Objects.requireNonNull(onSave);
    this.onCancel = Objects.requireNonNull(onCancel);

    setSpacing(24);
    setFillWidth(true);

    configureFields();
    configureFeedback();

    getChildren()
        .addAll(
            createHeading(),
            createPersonalSection(),
            createEmploymentSection(),
            createAddressSection(),
            createEmergencySection(),
            feedback,
            createActions());

    if (editing) {
      populate(existingEmployee);
    } else {
      hireDate.setValue(LocalDate.now());
    }
  }

  private PageHeader createHeading() {
    return new PageHeader(
        editing ? "Edit employee" : "Add employee",
        editing
            ? "Update employee #" + employeeId + "."
            : "Create a new employee record." + " The employee ID is generated automatically.");
  }

  private void configureFields() {
    firstName.setPromptText("First name");
    lastName.setPromptText("Last name");
    ssn.setPromptText("XXX-XX-XXXX");

    email.setPromptText("employee@example.com");
    division.setPromptText("Department or division");
    jobTitle.setPromptText("Job title");
    salary.setPromptText("50000.00");
    phone.setPromptText("404-555-0100");

    street.setPromptText("Street address");
    city.setPromptText("City");
    state.setPromptText("GA");
    zip.setPromptText("30303");

    emergencyContactName.setPromptText("Full name");
    emergencyContactPhone.setPromptText("Phone number");

    dateOfBirth.setEditable(false);
    hireDate.setEditable(false);

    dateOfBirth.setMaxWidth(Double.MAX_VALUE);
    hireDate.setMaxWidth(Double.MAX_VALUE);
  }

  private VBox createPersonalSection() {
    var grid = createGrid();

    addField(grid, "First name", firstName, 0, 0);
    addField(grid, "Last name", lastName, 1, 0);
    addField(grid, "Date of birth", dateOfBirth, 0, 1);
    addField(grid, "SSN", ssn, 1, 1);

    return createSection("Personal information", grid);
  }

  private VBox createEmploymentSection() {
    var grid = createGrid();

    addField(grid, "Email address", email, 0, 0);
    addField(grid, "Hire date", hireDate, 1, 0);
    addField(grid, "Division", division, 0, 1);
    addField(grid, "Job title", jobTitle, 1, 1);
    addField(grid, "Annual salary ($)", salary, 0, 2);
    addField(grid, "Mobile / phone", phone, 1, 2);

    return createSection("Employment information", grid);
  }

  private VBox createAddressSection() {
    var grid = createGrid();

    addField(grid, "Street address", street, 0, 0);
    addField(grid, "City", city, 1, 0);
    addField(grid, "State", state, 0, 1);
    addField(grid, "ZIP code", zip, 1, 1);

    return createSection("Address", grid);
  }

  private VBox createEmergencySection() {
    var grid = createGrid();

    addField(grid, "Emergency contact name", emergencyContactName, 0, 0);

    addField(grid, "Emergency contact phone", emergencyContactPhone, 1, 0);

    return createSection("Emergency contact", grid);
  }

  private GridPane createGrid() {
    var grid = new GridPane();

    grid.setHgap(20);
    grid.setVgap(16);

    for (int index = 0; index < 2; index++) {
      var column = new ColumnConstraints();

      column.setPercentWidth(50);
      column.setHgrow(Priority.ALWAYS);

      grid.getColumnConstraints().add(column);
    }

    return grid;
  }

  private void addField(GridPane grid, String name, Node control, int column, int row) {
    var label = new Label(name);

    label.setLabelFor(control);

    label.setStyle(
        """
        -fx-font-size: 13px;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_PRIMARY));

    if (control instanceof Region region) {
      region.setMaxWidth(Double.MAX_VALUE);
      region.setMinHeight(40);
    }

    var field = new VBox(8, label, control);

    field.setFillWidth(true);

    grid.add(field, column, row);
  }

  private VBox createSection(String title, Node content) {
    var heading = new Label(title);

    heading.setStyle(
        """
        -fx-font-size: 18px;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_PRIMARY));

    var section = new VBox(20, heading, content);

    section.setPadding(new Insets(20));

    section.setStyle(
        """
        -fx-background-color: %s;
        -fx-background-radius: 8px;
        -fx-border-color: %s;
        -fx-border-radius: 8px;
        """
            .formatted(Theme.SURFACE, Theme.BORDER));

    return section;
  }

  private HBox createActions() {
    var spacer = new Region();

    HBox.setHgrow(spacer, Priority.ALWAYS);

    var cancel = new ActionButton("Cancel", ActionButton.Variant.SECONDARY, onCancel);

    var save =
        new ActionButton(
            editing ? "Save changes" : "Save employee", ActionButton.Variant.PRIMARY, this::submit);

    var actions = new HBox(12, spacer, cancel, save);

    actions.setAlignment(Pos.CENTER_RIGHT);

    return actions;
  }

  private void configureFeedback() {
    feedback.setWrapText(true);
    feedback.setVisible(false);
    feedback.setManaged(false);

    feedback.setStyle(
        """
        -fx-font-size: 13px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.ERROR));
  }

  private void populate(EmployeeRow employee) {
    firstName.setText(employee.firstName());
    lastName.setText(employee.lastName());
    dateOfBirth.setValue(employee.dateOfBirth());
    ssn.setText(employee.ssn());

    email.setText(employee.email());
    hireDate.setValue(employee.hireDate());
    division.setText(employee.division());
    jobTitle.setText(employee.jobTitle());
    salary.setText(employee.salary().toPlainString());
    phone.setText(employee.phone());

    street.setText(employee.street());
    city.setText(employee.city());
    state.setText(employee.state());
    zip.setText(employee.zip());

    emergencyContactName.setText(employee.emergencyContactName());

    emergencyContactPhone.setText(employee.emergencyContactPhone());
  }

  private void submit() {
    feedback.setVisible(false);
    feedback.setManaged(false);

    try {
      validate();

      var employee =
          new EmployeeRow(
              employeeId,
              firstName.getText().strip(),
              lastName.getText().strip(),
              dateOfBirth.getValue(),
              normalizeSsn(ssn.getText()),
              email.getText().strip(),
              hireDate.getValue(),
              division.getText().strip(),
              jobTitle.getText().strip(),
              parseSalary(),
              phone.getText().strip(),
              street.getText().strip(),
              city.getText().strip(),
              state.getText().strip().toUpperCase(Locale.ROOT),
              zip.getText().strip(),
              emergencyContactName.getText().strip(),
              emergencyContactPhone.getText().strip());

      onSave.accept(employee);

    } catch (IllegalArgumentException exception) {
      showError(exception.getMessage());
    }
  }

  private void validate() {
    require(firstName, "First name");
    require(lastName, "Last name");
    require(ssn, "SSN");
    require(email, "Email");
    require(division, "Division");
    require(jobTitle, "Job title");
    require(salary, "Salary");
    require(phone, "Phone number");
    require(street, "Street address");
    require(city, "City");
    require(state, "State");
    require(zip, "ZIP code");
    require(emergencyContactName, "Emergency contact name");
    require(emergencyContactPhone, "Emergency contact phone");

    if (dateOfBirth.getValue() == null) {
      throw new IllegalArgumentException("Date of birth is required.");
    }

    if (dateOfBirth.getValue().isAfter(LocalDate.now())) {
      throw new IllegalArgumentException("Date of birth cannot be in the future.");
    }

    if (hireDate.getValue() == null) {
      throw new IllegalArgumentException("Hire date is required.");
    }

    if (hireDate.getValue().isBefore(dateOfBirth.getValue())) {
      throw new IllegalArgumentException("Hire date cannot precede date of birth.");
    }

    normalizeSsn(ssn.getText());

    if (!email.getText().strip().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
      throw new IllegalArgumentException("Enter a valid email address.");
    }

    if (!state.getText().strip().matches("[a-zA-Z]{2}")) {
      throw new IllegalArgumentException("State must be a two-letter abbreviation.");
    }

    if (!zip.getText().strip().matches("\\d{5}(-\\d{4})?")) {
      throw new IllegalArgumentException("Enter a valid ZIP code.");
    }

    validatePhone(phone, "Phone number");

    validatePhone(emergencyContactPhone, "Emergency contact phone");

    parseSalary();
  }

  private void require(TextField field, String name) {
    if (field.getText().isBlank()) {
      field.requestFocus();

      throw new IllegalArgumentException(name + " is required.");
    }
  }

  private void validatePhone(TextField field, String name) {
    var value = field.getText().strip();
    var digits = value.replaceAll("\\D", "");

    if (!value.matches("[+0-9().\\s-]+") || digits.length() < 7 || digits.length() > 15) {
      throw new IllegalArgumentException(name + " is invalid.");
    }
  }

  private String normalizeSsn(String value) {
    var digits = value.strip().replace("-", "");

    if (!digits.matches("\\d{9}")) {
      throw new IllegalArgumentException("SSN must contain nine digits.");
    }

    return digits.substring(0, 3) + "-" + digits.substring(3, 5) + "-" + digits.substring(5);
  }

  private BigDecimal parseSalary() {
    try {
      var value = new BigDecimal(salary.getText().strip());

      if (value.signum() <= 0 || value.stripTrailingZeros().scale() > 2) {
        throw new NumberFormatException();
      }

      return value.setScale(2);

    } catch (NumberFormatException exception) {
      throw new IllegalArgumentException(
          "Salary must be positive with at most two decimal places.");
    }
  }

  private void showError(String message) {
    feedback.setText(message);
    feedback.setManaged(true);
    feedback.setVisible(true);
  }
}
