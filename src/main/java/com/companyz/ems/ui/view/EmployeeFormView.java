package com.companyz.ems.ui.view;

import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.FormField;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.component.Ui;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.theme.Theme;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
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

  private final DatePicker hireDate = new DatePicker();
  private final ComboBox<String> division = new ComboBox<>();
  private final ComboBox<String> jobTitle = new ComboBox<>();
  private final TextField salary = new TextField();

  private final TextField email = new TextField();
  private final TextField phone = new TextField();
  private final TextField street = new TextField();
  private final TextField city = new TextField();
  private final TextField state = new TextField();
  private final TextField zip = new TextField();

  private final TextField emergencyContactName = new TextField();
  private final TextField emergencyContactPhone = new TextField();

  private final Map<Control, FormField> fields = new LinkedHashMap<>();

  private final Label feedback = Ui.label("", Theme.FONT_LABEL, Theme.ERROR, false);

  private final Label changeStatus = Ui.caption("");

  private final List<Object> initialValues;

  private Control firstInvalid;

  public EmployeeFormView(
      int employeeId,
      EmployeeRow existingEmployee,
      List<String> divisions,
      List<String> jobTitles,
      Consumer<EmployeeRow> onSave,
      Runnable onCancel) {

    this.employeeId = employeeId;
    this.editing = existingEmployee != null;

    this.onSave = Objects.requireNonNull(onSave);
    this.onCancel = Objects.requireNonNull(onCancel);

    setSpacing(Theme.SPACE_6);
    setFillWidth(true);

    division.getItems().setAll(divisions);
    jobTitle.getItems().setAll(jobTitles);

    configureFields();

    getChildren()
        .addAll(
            createHeading(existingEmployee),
            Ui.divider(),
            createPersonalSection(),
            Ui.divider(),
            createEmploymentSection(),
            Ui.divider(),
            createContactSection(),
            Ui.divider(),
            createEmergencySection(),
            Ui.divider(),
            feedback,
            createActions());

    if (editing) {
      populate(existingEmployee);
    } else {
      hireDate.setValue(LocalDate.now());
    }

    initialValues = snapshot();

    configureListeners();
    updateChangeStatus();
    clearFeedback();
  }

  private HBox createHeading(EmployeeRow employee) {

    var heading =
        new PageHeader(
            editing ? "Edit employee" : "Add employee",
            editing
                ? employee.name() + " — Employee #" + employeeId
                : "Employee ID will be assigned automatically when saved.");

    heading.setMinWidth(0);
    HBox.setHgrow(heading, Priority.ALWAYS);

    var header = new HBox(Theme.SPACE_4, heading, changeStatus);

    header.setAlignment(Pos.CENTER_LEFT);

    return header;
  }

  private void configureFields() {

    firstName.setPromptText("First name");
    lastName.setPromptText("Last name");
    ssn.setPromptText("XXX-XX-XXXX");

    dateOfBirth.setEditable(false);
    dateOfBirth.setPromptText("Select date of birth");

    hireDate.setEditable(false);
    hireDate.setPromptText("Select hire date");

    division.setPromptText("Select division");
    jobTitle.setPromptText("Select job title");

    division.setEditable(false);
    jobTitle.setEditable(false);

    salary.setPromptText("50000.00");

    email.setPromptText("name@example.com");
    phone.setPromptText("Phone number");
    street.setPromptText("Street address");
    city.setPromptText("City");
    state.setPromptText("GA");
    zip.setPromptText("ZIP code");

    emergencyContactName.setPromptText("Full name");
    emergencyContactPhone.setPromptText("Phone number");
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

    addField(grid, "Division", division, 0, 0);
    addField(grid, "Job title", jobTitle, 1, 0);
    addField(grid, "Hire date", hireDate, 0, 1);
    addField(grid, "Annual salary ($)", salary, 1, 1);

    return createSection("Employment information", grid);
  }

  private VBox createContactSection() {

    var grid = createGrid();

    addField(grid, "Email address", email, 0, 0);
    addField(grid, "Phone number", phone, 1, 0);

    var addressField = registerField("Street address", street);

    grid.add(addressField, 0, 1, 2, 1);

    addField(grid, "City", city, 0, 2);
    addField(grid, "State", state, 1, 2);
    addField(grid, "ZIP code", zip, 0, 3);

    return createSection("Contact and address", grid);
  }

  private VBox createEmergencySection() {

    var grid = createGrid();

    addField(grid, "Contact name", emergencyContactName, 0, 0);
    addField(grid, "Contact phone", emergencyContactPhone, 1, 0);

    return createSection("Emergency contact", grid);
  }

  private GridPane createGrid() {

    var grid = new GridPane();

    grid.setHgap(Theme.SPACE_5);
    grid.setVgap(Theme.SPACE_4);

    for (int index = 0; index < 2; index++) {

      var column = new ColumnConstraints();

      column.setPercentWidth(50);
      column.setHgrow(Priority.ALWAYS);

      grid.getColumnConstraints().add(column);
    }

    return grid;
  }

  private FormField registerField(String title, Control control) {

    var field = new FormField(title, control);

    fields.put(control, field);

    return field;
  }

  private void addField(GridPane grid, String title, Control control, int column, int row) {

    grid.add(registerField(title, control), column, row);
  }

  private VBox createSection(String title, Node content) {

    return new VBox(Theme.SPACE_4, Ui.sectionTitle(title), content);
  }

  private HBox createActions() {

    var spacer = new Region();

    HBox.setHgrow(spacer, Priority.ALWAYS);

    var cancel = new ActionButton("Cancel", ActionButton.Variant.SECONDARY, onCancel);

    var save =
        new ActionButton(
            editing ? "Save changes" : "Save employee", ActionButton.Variant.PRIMARY, this::submit);

    var actions =
        new HBox(Theme.SPACE_3, Ui.caption("All fields are required."), spacer, cancel, save);

    actions.setAlignment(Pos.CENTER_LEFT);

    return actions;
  }

  private void configureListeners() {

    fields.forEach((control, field) -> {
      if (control instanceof TextField input) {

        input.textProperty().addListener((observable, previous, current) -> onFieldChanged(field));

      } else if (control instanceof DatePicker input) {

        input.valueProperty().addListener((observable, previous, current) -> onFieldChanged(field));

      } else if (control instanceof ComboBox<?> input) {

        input.valueProperty().addListener((observable, previous, current) -> onFieldChanged(field));
      }
    });
  }

  private void onFieldChanged(FormField field) {

    field.clearError();
    clearFeedback();
    updateChangeStatus();
  }

  private List<Object> snapshot() {

    return fields.keySet().stream()
        .map(control -> {
          if (control instanceof TextField input) {
            return (Object) input.getText();
          }

          if (control instanceof DatePicker input) {
            return (Object) input.getValue();
          }

          if (control instanceof ComboBox<?> input) {
            return (Object) input.getValue();
          }

          throw new IllegalStateException("Unsupported form control.");
        })
        .toList();
  }

  public boolean hasUnsavedChanges() {

    return !initialValues.equals(snapshot());
  }

  private void updateChangeStatus() {

    changeStatus.setText(hasUnsavedChanges() ? "Unsaved changes" : "");
  }

  private void populate(EmployeeRow employee) {

    firstName.setText(employee.firstName());
    lastName.setText(employee.lastName());
    dateOfBirth.setValue(employee.dateOfBirth());
    ssn.setText(employee.ssn());

    hireDate.setValue(employee.hireDate());

    division.setValue(employee.division().isBlank() ? null : employee.division());

    jobTitle.setValue(employee.jobTitle().isBlank() ? null : employee.jobTitle());

    salary.setText(employee.salary().toPlainString());

    email.setText(employee.email());
    phone.setText(employee.phone());
    street.setText(employee.street());
    city.setText(employee.city());
    state.setText(employee.state());
    zip.setText(employee.zip());

    emergencyContactName.setText(employee.emergencyContactName());

    emergencyContactPhone.setText(employee.emergencyContactPhone());
  }

  private void submit() {

    clearValidation();

    if (!validate()) {

      showError("Correct the highlighted fields before saving.");

      focusInvalidField();

      return;
    }

    var employee =
        new EmployeeRow(
            employeeId,
            text(firstName),
            text(lastName),
            dateOfBirth.getValue(),
            normalizeSsn(text(ssn)),
            text(email),
            hireDate.getValue(),
            text(division),
            text(jobTitle),
            new BigDecimal(text(salary)).setScale(2),
            text(phone),
            text(street),
            text(city),
            text(state).toUpperCase(Locale.ROOT),
            text(zip),
            text(emergencyContactName),
            text(emergencyContactPhone));

    try {

      onSave.accept(employee);

    } catch (IllegalArgumentException exception) {

      showError(exception.getMessage());
    }
  }

  private boolean validate() {

    require(firstName, "First name");
    require(lastName, "Last name");

    validateDates();
    validateSsn();

    require(division, "Division");
    require(jobTitle, "Job title");

    validateSalary();
    validateEmail();
    validatePhone(phone, "Phone number");

    require(street, "Street address");
    require(city, "City");

    if (require(state, "State") && !text(state).matches("[a-zA-Z]{2}")) {

      invalidate(state, "Use a two-letter state abbreviation.");
    }

    if (require(zip, "ZIP code") && !text(zip).matches("\\d{5}(-\\d{4})?")) {

      invalidate(zip, "Enter a valid ZIP code.");
    }

    require(emergencyContactName, "Emergency contact name");

    validatePhone(emergencyContactPhone, "Emergency contact phone");

    return firstInvalid == null;
  }

  private void validateDates() {

    var birth = dateOfBirth.getValue();
    var hired = hireDate.getValue();

    if (birth == null) {

      invalidate(dateOfBirth, "Date of birth is required.");

    } else if (birth.isAfter(LocalDate.now())) {

      invalidate(dateOfBirth, "Date of birth cannot be in the future.");
    }

    if (hired == null) {

      invalidate(hireDate, "Hire date is required.");

    } else if (birth != null && hired.isBefore(birth)) {

      invalidate(hireDate, "Hire date cannot precede date of birth.");
    }
  }

  private void validateSsn() {

    if (!require(ssn, "SSN")) {
      return;
    }

    if (!text(ssn).matches("\\d{9}|\\d{3}-\\d{2}-\\d{4}")) {

      invalidate(ssn, "SSN must contain nine digits.");
    }
  }

  private void validateEmail() {

    if (!require(email, "Email address")) {
      return;
    }

    if (!text(email).matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

      invalidate(email, "Enter a valid email address.");
    }
  }

  private void validatePhone(TextField field, String title) {

    if (!require(field, title)) {
      return;
    }

    var value = text(field);

    var digits = value.replaceAll("\\D", "");

    if (!value.matches("[+0-9().\\s-]+") || digits.length() < 7 || digits.length() > 15) {

      invalidate(field, "Enter a valid phone number.");
    }
  }

  private void validateSalary() {

    if (!require(salary, "Annual salary")) {
      return;
    }

    var value = text(salary);

    if (!value.matches("\\d{1,8}(\\.\\d{1,2})?") || new BigDecimal(value).signum() <= 0) {

      invalidate(salary, "Enter a positive salary up to 99999999.99.");
    }
  }

  private boolean require(TextField field, String title) {

    if (text(field).isBlank()) {

      invalidate(field, title + " is required.");

      return false;
    }

    return true;
  }

  private boolean require(ComboBox<String> field, String title) {

    if (field.getValue() == null || !field.getItems().contains(field.getValue())) {

      invalidate(field, "Select an existing " + title.toLowerCase(Locale.ROOT) + ".");

      return false;
    }

    return true;
  }

  private String normalizeSsn(String value) {

    var digits = value.replace("-", "");

    return digits.substring(0, 3) + "-" + digits.substring(3, 5) + "-" + digits.substring(5);
  }

  private String text(TextField field) {

    return field.getText().strip();
  }

  private String text(ComboBox<String> field) {

    return Objects.toString(field.getValue(), "").strip();
  }

  private void invalidate(Control control, String message) {

    fields.get(control).setError(message);

    if (firstInvalid == null) {
      firstInvalid = control;
    }
  }

  private void clearValidation() {

    firstInvalid = null;

    fields.values().forEach(FormField::clearError);

    clearFeedback();
  }

  private void focusInvalidField() {

    var target = firstInvalid;

    if (target == null) {
      return;
    }

    target.requestFocus();

    Platform.runLater(() -> {
      if (target.getScene() != null) {
        revealField(target);
      }
    });
  }

  private void revealField(Control target) {

    Node ancestor = target.getParent();

    while (ancestor != null && !(ancestor instanceof ScrollPane)) {

      ancestor = ancestor.getParent();
    }

    if (!(ancestor instanceof ScrollPane scroll)) {
      return;
    }

    var content = scroll.getContent();

    if (content == null) {
      return;
    }

    var sceneBounds = target.localToScene(target.getBoundsInLocal());

    var contentBounds = content.sceneToLocal(sceneBounds);

    double available =
        content.getLayoutBounds().getHeight() - scroll.getViewportBounds().getHeight();

    if (available <= 0) {
      return;
    }

    double fraction =
        Math.max(0, Math.min(1, (contentBounds.getMinY() - Theme.SPACE_8) / available));

    scroll.setVvalue(scroll.getVmin() + fraction * (scroll.getVmax() - scroll.getVmin()));
  }

  private void showError(String message) {

    feedback.setText(message);
    feedback.setManaged(true);
    feedback.setVisible(true);
  }

  private void clearFeedback() {

    feedback.setText("");
    feedback.setManaged(false);
    feedback.setVisible(false);
  }
}
