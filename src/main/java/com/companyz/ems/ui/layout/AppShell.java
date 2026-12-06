package com.companyz.ems.ui.layout;

import com.companyz.ems.security.Role;
import com.companyz.ems.security.UserSession;
import com.companyz.ems.ui.mock.DemoEmployees;
import com.companyz.ems.ui.mock.DemoPayroll;
import com.companyz.ems.ui.model.EmployeeRow;
import com.companyz.ems.ui.model.NewHireRow;
import com.companyz.ems.ui.model.PayrollRow;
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
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

public final class AppShell extends BorderPane {

  private final StackPane content = new StackPane();

  private final ScrollPane scrollPane = new ScrollPane(content);

  private final ObservableList<EmployeeRow> employees;

  private final List<PayrollRow> payroll;

  private final Optional<EmployeeRow> ownEmployee;

  private final List<NewHireRow> publicNewHires;

  private final UserSession session;

  private final Role role;

  private final Header header;

  private final Sidebar sidebar;

  private int nextEmployeeId;

  public AppShell(UserSession session, Runnable onSignOut) {

    this.session = Objects.requireNonNull(session);

    this.role = session.role();

    Objects.requireNonNull(onSignOut);

    var demoEmployees = DemoEmployees.create();

    var demoPayroll = DemoPayroll.create();

    if (session.isAdmin()) {

      employees = FXCollections.observableArrayList(demoEmployees);

      payroll = List.copyOf(demoPayroll);

      ownEmployee = Optional.empty();

    } else {

      employees = FXCollections.observableArrayList();

      ownEmployee =
          demoEmployees.stream()
              .filter(employee -> employee.id() == session.employeeId())
              .findFirst();

      payroll =
          demoPayroll.stream()
              .filter(statement -> statement.employeeId() == session.employeeId())
              .toList();
    }

    publicNewHires = demoEmployees.stream().map(NewHireRow::fromEmployee).toList();

    nextEmployeeId = employees.stream().mapToInt(EmployeeRow::id).max().orElse(1000) + 1;

    header = new Header();

    sidebar = new Sidebar(session, this::showPage, onSignOut);

    configureLayout();

    configureContent();

    var workspace = new BorderPane();

    workspace.setMinWidth(0);

    workspace.setTop(header);

    workspace.setCenter(scrollPane);

    setLeft(sidebar);

    setCenter(workspace);

    showPage(Route.DASHBOARD);
  }

  private void configureLayout() {

    setStyle(
        """
        -fx-background-color: %s;
        """
            .formatted(Theme.BACKGROUND));
  }

  private void configureContent() {

    content.setAlignment(Pos.TOP_LEFT);

    content.setPadding(new Insets(Theme.SPACE_6, Theme.SPACE_8, Theme.SPACE_8, Theme.SPACE_8));

    content.setStyle(
        """
        -fx-background-color: %s;
        """
            .formatted(Theme.BACKGROUND));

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

  private void showPage(Route route) {

    Objects.requireNonNull(route);

    if (!route.isAccessibleBy(role)) {

      throw new IllegalArgumentException("Route is not accessible: " + route);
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
              session, employees, payroll, ownEmployee, createNewHireRows(), this::showPage);

      case EMPLOYEES -> new EmployeeListView(employees, this::showPage, this::showEditEmployee);

      case ADD_EMPLOYEE ->
          new EmployeeFormView(
              nextEmployeeId, null, this::addEmployee, () -> showPage(Route.EMPLOYEES));

      case SALARY_MANAGEMENT -> new SalaryManagementView(employees);

      case REPORTS -> new ReportsView(employees, payroll);

      case NEW_HIRES -> new NewHiresView(createNewHireRows());

      case PERSONAL_INFORMATION -> new PersonalInformationView(requireEmployeeId(), ownEmployee);

      case PAY_HISTORY -> new PayHistoryView(requireEmployeeId(), payroll);
    };
  }

  private List<NewHireRow> createNewHireRows() {

    if (!session.isAdmin()) {

      return publicNewHires;
    }

    return employees.stream().map(NewHireRow::fromEmployee).toList();
  }

  private void showEditEmployee(EmployeeRow employee) {

    requireAdmin();

    var view =
        new EmployeeFormView(
            employee.id(), employee, this::updateEmployee, () -> showPage(Route.EMPLOYEES));

    displayView(Route.EMPLOYEES, view);
  }

  private void addEmployee(EmployeeRow employee) {

    requireAdmin();

    validateUniqueEmployee(employee);

    if (employee.id() != nextEmployeeId) {

      throw new IllegalArgumentException("Invalid employee ID.");
    }

    employees.add(employee);

    nextEmployeeId++;

    showPage(Route.EMPLOYEES);
  }

  private void updateEmployee(EmployeeRow employee) {

    requireAdmin();

    validateUniqueEmployee(employee);

    for (int index = 0; index < employees.size(); index++) {

      if (employees.get(index).id() == employee.id()) {

        employees.set(index, employee);

        showPage(Route.EMPLOYEES);

        return;
      }
    }

    throw new IllegalArgumentException("Employee record was not found.");
  }

  private void validateUniqueEmployee(EmployeeRow employee) {

    for (var existing : employees) {

      if (existing.id() == employee.id()) {
        continue;
      }

      if (existing.ssn().equals(employee.ssn())) {

        throw new IllegalArgumentException("An employee with this SSN already exists.");
      }

      if (existing.email().equalsIgnoreCase(employee.email())) {

        throw new IllegalArgumentException("An employee with this email already exists.");
      }
    }
  }

  private void requireAdmin() {

    if (!session.isAdmin()) {

      throw new IllegalArgumentException("HR administrator privileges are required.");
    }
  }

  private int requireEmployeeId() {

    if (role != Role.EMPLOYEE || session.employeeId() == null) {

      throw new IllegalArgumentException("An employee session is required.");
    }

    return session.employeeId();
  }
}
