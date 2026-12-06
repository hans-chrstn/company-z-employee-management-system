package com.companyz.ems.ui.layout;

import com.companyz.ems.security.Role;
import com.companyz.ems.security.UserSession;
import com.companyz.ems.service.WorkspaceService;
import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.BackgroundTask;
import com.companyz.ems.ui.component.ToastHost;
import com.companyz.ems.ui.component.Ui;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.model.NewHireRow;
import com.companyz.ems.ui.model.PayrollRow;
import com.companyz.ems.ui.navigation.Route;
import com.companyz.ems.ui.theme.Theme;
import com.companyz.ems.ui.view.DashboardView;
import com.companyz.ems.ui.view.EmployeeAccountDialog;
import com.companyz.ems.ui.view.EmployeeFormView;
import com.companyz.ems.ui.view.EmployeeListView;
import com.companyz.ems.ui.view.NewHiresView;
import com.companyz.ems.ui.view.PayHistoryView;
import com.companyz.ems.ui.view.PersonalInformationView;
import com.companyz.ems.ui.view.ReportsView;
import com.companyz.ems.ui.view.SalaryManagementView;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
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

  private record PageData(
      List<EmployeeRow> employees,
      List<PayrollRow> payroll,
      Optional<EmployeeRow> ownEmployee,
      List<NewHireRow> newHires,
      List<String> divisions,
      List<String> jobTitles) {}

  private final ScrollPane scrollPane = new ScrollPane();

  private final ToastHost notifications = new ToastHost();

  private final WorkspaceService service;

  private final UserSession session;

  private final Role role;

  private final Header header;

  private final Sidebar sidebar;

  private Node currentView;

  private Route pendingRoute;

  private boolean busy;

  private boolean loadingPage;

  public AppShell(WorkspaceService service, Runnable onSignOut) {

    this.service = Objects.requireNonNull(service);

    session = Objects.requireNonNull(service.session());

    role = session.role();

    Objects.requireNonNull(onSignOut);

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

    scrollPane.setMinSize(0, 0);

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

    if (busy) {

      return false;
    }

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

      showError("Access denied.");

      return;
    }

    if (busy) {

      if (loadingPage) {

        pendingRoute = route;
      }

      return;
    }

    if (!confirmLeave()) {

      return;
    }

    loadPage(route, null);
  }

  private void loadPage(Route route, Integer editingEmployeeId) {

    if (busy) {

      return;
    }

    loadingPage = true;

    runDatabaseTask(
        () -> fetchPageData(route, editingEmployeeId),
        data -> {
          Node view;

          if (editingEmployeeId == null) {

            view = createView(route, data);

          } else {

            var employee =
                data.employees().stream()
                    .filter(row -> row.id() == editingEmployeeId)
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Employee no longer exists."));

            view =
                new EmployeeFormView(
                    employee.id(),
                    employee,
                    data.divisions(),
                    data.jobTitles(),
                    this::updateEmployee,
                    () -> showPage(Route.EMPLOYEES));
          }

          displayView(route, view);
        },
        this::finishPageLoad);
  }

  private void finishPageLoad() {

    loadingPage = false;

    var next = pendingRoute;

    pendingRoute = null;

    if (next != null) {

      showPage(next);
    }
  }

  private PageData fetchPageData(Route route, Integer editingEmployeeId) {

    boolean needsEmployees =
        session.isAdmin()
            && (route == Route.DASHBOARD
                || route == Route.EMPLOYEES
                || route == Route.SALARY_MANAGEMENT
                || route == Route.REPORTS);

    boolean needsPayroll =
        route == Route.DASHBOARD || route == Route.REPORTS || route == Route.PAY_HISTORY;

    boolean needsOwnEmployee =
        role == Role.EMPLOYEE && (route == Route.DASHBOARD || route == Route.PERSONAL_INFORMATION);

    boolean needsNewHires = route == Route.DASHBOARD || route == Route.NEW_HIRES;

    boolean needsReferenceData = route == Route.ADD_EMPLOYEE || editingEmployeeId != null;

    return new PageData(
        needsEmployees ? service.employees() : List.of(),
        needsPayroll ? service.payroll() : List.of(),
        needsOwnEmployee ? service.ownEmployee() : Optional.empty(),
        needsNewHires ? service.newHires() : List.of(),
        needsReferenceData ? service.divisions() : List.of(),
        needsReferenceData ? service.jobTitles() : List.of());
  }

  private void displayView(Route route, Node view) {

    Objects.requireNonNull(view);

    var container = new VBox(view);

    container.setAlignment(Pos.TOP_LEFT);

    container.setFillWidth(true);

    container.setMinWidth(0);

    container.setPadding(new Insets(Theme.SPACE_6, Theme.SPACE_8, Theme.SPACE_8, Theme.SPACE_8));

    container.setStyle("-fx-background-color: " + Theme.BACKGROUND + ";");

    scrollPane.setContent(container);

    currentView = view;

    header.setPageTitle(route);

    sidebar.setActivePage(route);

    scrollPane.setVvalue(0);

    scrollPane.setHvalue(0);

    scrollPane.requestLayout();
  }

  private Node createView(Route route, PageData data) {

    var employees = FXCollections.observableArrayList(data.employees());

    return switch (route) {
      case DASHBOARD ->
          new DashboardView(
              session,
              employees,
              data.payroll(),
              data.ownEmployee(),
              data.newHires(),
              this::showPage);

      case EMPLOYEES -> {
        var list =
            new EmployeeListView(
                employees, this::showPage, this::showEditEmployee, this::deleteEmployee);

        var createAccount =
            new ActionButton(
                "Create employee login",
                ActionButton.Variant.SECONDARY,
                () -> showCreateAccount(data.employees()));

        createAccount.setDisable(employees.isEmpty());

        list.getChildren()
            .addAll(
                Ui.divider(),
                Ui.sectionTitle("Employee accounts"),
                Ui.body("Create a login account for an existing employee."),
                createAccount);

        yield list;
      }

      case ADD_EMPLOYEE ->
          new EmployeeFormView(
              0,
              null,
              data.divisions(),
              data.jobTitles(),
              this::addEmployee,
              () -> showPage(Route.EMPLOYEES));

      case SALARY_MANAGEMENT -> new SalaryManagementView(employees, this::applySalaryIncreases);

      case REPORTS -> new ReportsView(employees, data.payroll());

      case NEW_HIRES -> new NewHiresView(data.newHires());

      case PERSONAL_INFORMATION ->
          new PersonalInformationView(requireEmployeeId(), data.ownEmployee());

      case PAY_HISTORY -> new PayHistoryView(requireEmployeeId(), data.payroll());
    };
  }

  private void showCreateAccount(List<EmployeeRow> employees) {

    if (busy || !session.isAdmin()) {

      return;
    }

    EmployeeAccountDialog.show(getScene().getWindow(), employees)
        .ifPresent(request -> {
          runDatabaseTask(
              () -> {
                try {

                  service.createEmployeeAccount(
                      request.employeeId(), request.username(), request.password());

                  return null;

                } finally {

                  Arrays.fill(request.password(), '\0');
                }
              },
              ignored ->
                  notifications.showSuccess("Account created", "The employee can now sign in."));
        });
  }

  private void showEditEmployee(EmployeeRow employee) {

    if (!session.isAdmin()) {

      showError("HR administrator privileges are required.");

      return;
    }

    if (!confirmLeave()) {

      return;
    }

    loadPage(Route.EMPLOYEES, employee.id());
  }

  private void addEmployee(EmployeeRow employee) {

    runMutation(
        () -> service.addEmployee(employee),
        Route.EMPLOYEES,
        "Employee added",
        "The employee record was created.");
  }

  private void updateEmployee(EmployeeRow employee) {

    runMutation(
        () -> service.updateEmployee(employee),
        Route.EMPLOYEES,
        "Changes saved",
        "The employee record was updated.");
  }

  private void deleteEmployee(EmployeeRow employee) {

    runMutation(
        () -> service.deleteEmployee(employee),
        Route.EMPLOYEES,
        "Employee deleted",
        "The employee record was removed.");
  }

  private void applySalaryIncreases(
      List<EmployeeRow> expectedEmployees, Map<Integer, BigDecimal> newSalaries) {

    var snapshot = List.copyOf(expectedEmployees);

    var replacements = Map.copyOf(newSalaries);

    runMutation(
        () -> service.applySalaryIncreases(snapshot, replacements),
        Route.SALARY_MANAGEMENT,
        "Salaries updated",
        replacements.size() + " employee salary record(s) updated.");
  }

  private void runMutation(Runnable operation, Route destination, String heading, String message) {

    runDatabaseTask(
        () -> {
          operation.run();

          return null;
        },
        ignored -> {
          displayView(
              destination,
              new VBox(
                  Theme.SPACE_3,
                  Ui.sectionTitle(heading),
                  Ui.body("Refreshing database records...")));

          notifications.showSuccess(heading, message);

          loadPage(destination, null);
        });
  }

  private <T> void runDatabaseTask(Callable<T> operation, Consumer<T> onSuccess) {

    runDatabaseTask(operation, onSuccess, () -> {});
  }

  private <T> void runDatabaseTask(
      Callable<T> operation, Consumer<T> onSuccess, Runnable onFinished) {

    if (busy) {

      return;
    }

    setBusy(true);

    BackgroundTask.run(
        operation,
        result -> {
          setBusy(false);

          try {

            onSuccess.accept(result);

          } catch (RuntimeException exception) {

            showFailure(exception);

          } finally {

            onFinished.run();
          }
        },
        failure -> {
          setBusy(false);

          try {

            showFailure(failure);

          } finally {

            onFinished.run();
          }
        });
  }

  private void setBusy(boolean value) {

    busy = value;

    scrollPane.setDisable(value);

    setCursor(value ? Cursor.WAIT : Cursor.DEFAULT);
  }

  private void showFailure(Throwable exception) {

    System.err.println("Workspace operation failed: " + exception.getClass().getName());

    if (exception instanceof IllegalArgumentException && exception.getMessage() != null) {

      showError(exception.getMessage());

    } else {

      for (var frame : exception.getStackTrace()) {

        System.err.println("    at " + frame);
      }

      showError("The operation could not be completed. " + "Please try again.");
    }
  }

  private void showError(String message) {

    var dialog = new Alert(Alert.AlertType.ERROR);

    if (getScene() != null && getScene().getWindow() != null) {

      dialog.initOwner(getScene().getWindow());
    }

    dialog.setTitle("Company Z");

    dialog.setHeaderText("Unable to complete the operation");

    dialog.setContentText(message);

    Ui.configureDialog(dialog.getDialogPane());

    dialog.showAndWait();
  }

  private int requireEmployeeId() {

    if (role != Role.EMPLOYEE || session.employeeId() == null) {

      throw new IllegalArgumentException("An employee session is required.");
    }

    return session.employeeId();
  }
}
