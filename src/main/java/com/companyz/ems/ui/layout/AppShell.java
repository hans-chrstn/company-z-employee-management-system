package com.companyz.ems.ui.layout;

import com.companyz.ems.security.Role;
import com.companyz.ems.security.UserSession;
import com.companyz.ems.service.WorkspaceService;
import com.companyz.ems.ui.component.ToastHost;
import com.companyz.ems.ui.component.Ui;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.navigation.Route;
import com.companyz.ems.ui.theme.Theme;
import com.companyz.ems.ui.view.DashboardView;
import com.companyz.ems.ui.view.EmployeeFormView;
import com.companyz.ems.ui.view.EmployeeListView;
import com.companyz.ems.ui.view.NewHiresView;
import com.companyz.ems.ui.view.PayHistoryView;
import com.companyz.ems.ui.view.PersonalInformationView;
import com.companyz.ems.ui.view.ReportsView;
import com.companyz.ems.ui.view.SalaryManagementView;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public final class AppShell extends BorderPane {

  private final StackPane content = new StackPane();

  private final ScrollPane scrollPane = new ScrollPane(content);

  private final ToastHost notifications = new ToastHost();

  private final WorkspaceService service;

  private final ObservableList<EmployeeRow> employees;

  private final UserSession session;
  private final Role role;

  private final Header header;
  private final Sidebar sidebar;

  public AppShell(WorkspaceService service, Runnable onSignOut) {

    this.service = Objects.requireNonNull(service);

    session = Objects.requireNonNull(service.session());

    role = session.role();

    Objects.requireNonNull(onSignOut);

    employees = FXCollections.observableArrayList(service.employees());

    header = new Header();

    sidebar =
        new Sidebar(
            session,
            this::showPage,
            () -> {
              if (confirmLeave()) {
                notifications.clear();
                onSignOut.run();
              }
            });

    configureLayout();
    configureContent();

    var workspace = new BorderPane();

    workspace.setMinWidth(0);
    workspace.setTop(header);
    workspace.setCenter(scrollPane);

    var workspaceLayer = new StackPane(workspace, notifications);

    workspaceLayer.setMinSize(0, 0);

    setLeft(sidebar);
    setCenter(workspaceLayer);

    showPage(Route.DASHBOARD);
  }

  private void configureLayout() {
    setStyle("-fx-background-color: " + Theme.BACKGROUND + ";");
  }

  private void configureContent() {
    content.setAlignment(Pos.TOP_LEFT);

    content.setPadding(new Insets(Theme.SPACE_6, Theme.SPACE_8, Theme.SPACE_8, Theme.SPACE_8));

    content.setStyle("-fx-background-color: " + Theme.BACKGROUND + ";");

    scrollPane.setFitToWidth(true);
    scrollPane.setFitToHeight(false);
    scrollPane.setPannable(false);

    scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

    scrollPane.setStyle(
        """
        -fx-background-color: transparent;
        -fx-background: %s;
        -fx-background-insets: 0;
        -fx-padding: 0;
        """
            .formatted(Theme.BACKGROUND));
  }

  public boolean confirmLeave() {
    if (content.getChildren().isEmpty()) {
      return true;
    }

    var currentView = content.getChildren().getFirst();

    if (!(currentView instanceof EmployeeFormView form) || !form.hasUnsavedChanges()) {

      return true;
    }

    var discard = new ButtonType("Discard changes", ButtonBar.ButtonData.OK_DONE);

    var keepEditing = new ButtonType("Keep editing", ButtonBar.ButtonData.CANCEL_CLOSE);

    var dialog = new Alert(Alert.AlertType.CONFIRMATION, "", discard, keepEditing);

    dialog.initOwner(getScene().getWindow());

    dialog.setTitle("Unsaved changes");
    dialog.setHeaderText(null);
    dialog.setGraphic(null);

    var pane = dialog.getDialogPane();

    Ui.configureDialog(pane);

    pane.setContent(
        new VBox(
            Theme.SPACE_3,
            Ui.sectionTitle("Discard unsaved changes?"),
            Ui.body(
                "Your changes have not been saved. " + "Leaving this form will discard them.")));

    pane.setPrefWidth(440);

    var discardButton = (Button) pane.lookupButton(discard);

    var keepEditingButton = (Button) pane.lookupButton(keepEditing);

    discardButton.getStyleClass().add("action-danger");

    discardButton.setDefaultButton(false);
    keepEditingButton.setDefaultButton(true);

    dialog.setOnShown(event -> keepEditingButton.requestFocus());

    return dialog.showAndWait().filter(result -> result == discard).isPresent();
  }

  private void showPage(Route route) {
    Objects.requireNonNull(route);

    if (!route.isAccessibleBy(role)) {
      throw new IllegalArgumentException("Route is not accessible: " + route);
    }

    if (!confirmLeave()) {
      return;
    }

    displayView(route, createView(route));
  }

  private void displayView(Route route, Node view) {

    header.setPageTitle(route);
    sidebar.setActivePage(route);

    content.getChildren().setAll(view);

    scrollPane.setVvalue(0);
    scrollPane.setHvalue(0);
  }

  private Node createView(Route route) {
    return switch (route) {
      case DASHBOARD ->
          new DashboardView(
              session,
              employees,
              service.payroll(),
              service.ownEmployee(),
              service.newHires(),
              this::showPage);

      case EMPLOYEES ->
          new EmployeeListView(
              employees, this::showPage, this::showEditEmployee, this::deleteEmployee);

      case ADD_EMPLOYEE ->
          new EmployeeFormView(
              service.nextEmployeeId(), null, this::addEmployee, () -> showPage(Route.EMPLOYEES));

      case SALARY_MANAGEMENT -> new SalaryManagementView(employees, this::applySalaryIncreases);

      case REPORTS -> new ReportsView(employees, service.payroll());

      case NEW_HIRES -> new NewHiresView(service.newHires());

      case PERSONAL_INFORMATION ->
          new PersonalInformationView(requireEmployeeId(), service.ownEmployee());

      case PAY_HISTORY -> new PayHistoryView(requireEmployeeId(), service.payroll());
    };
  }

  private void showEditEmployee(EmployeeRow employee) {

    if (!session.isAdmin()) {
      throw new IllegalArgumentException("HR administrator privileges are required.");
    }

    if (!confirmLeave()) {
      return;
    }

    var view =
        new EmployeeFormView(
            employee.id(), employee, this::updateEmployee, () -> showPage(Route.EMPLOYEES));

    displayView(Route.EMPLOYEES, view);
  }

  private void addEmployee(EmployeeRow employee) {
    service.addEmployee(employee);

    refreshEmployees();

    returnToEmployeesAfterSave();

    notifications.showSuccess("Employee added", "The employee record was created.");
  }

  private void updateEmployee(EmployeeRow employee) {
    service.updateEmployee(employee);

    refreshEmployees();

    returnToEmployeesAfterSave();

    notifications.showSuccess("Changes saved", "The employee record was updated.");
  }

  private void deleteEmployee(EmployeeRow employee) {
    service.deleteEmployee(employee);

    refreshEmployees();
  }

  private void applySalaryIncreases(
      List<EmployeeRow> expectedEmployees, Map<Integer, BigDecimal> newSalaries) {

    service.applySalaryIncreases(expectedEmployees, newSalaries);

    refreshEmployees();
  }

  private void refreshEmployees() {
    employees.setAll(service.employees());
  }

  private void returnToEmployeesAfterSave() {
    displayView(Route.EMPLOYEES, createView(Route.EMPLOYEES));
  }

  private int requireEmployeeId() {
    if (role != Role.EMPLOYEE || session.employeeId() == null) {

      throw new IllegalArgumentException("An employee session is required.");
    }

    return session.employeeId();
  }
}
