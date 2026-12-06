package com.companyz.ems.ui.view;

import com.companyz.ems.security.Role;
import com.companyz.ems.ui.component.ActionButton;
import com.companyz.ems.ui.component.PageHeader;
import com.companyz.ems.ui.component.StatCard;
import com.companyz.ems.ui.navigation.Route;
import com.companyz.ems.ui.theme.Theme;
import java.util.Objects;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public final class DashboardView extends VBox {

  private final Role role;
  private final Consumer<Route> onNavigate;

  public DashboardView(Role role, Consumer<Route> onNavigate) {
    this.role = Objects.requireNonNull(role);

    this.onNavigate = Objects.requireNonNull(onNavigate);

    setSpacing(24);
    setFillWidth(true);

    getChildren().add(new PageHeader("Welcome back", "Here's what's happening at Company Z."));

    switch (role) {
      case HR_ADMIN -> buildAdminDashboard();
      case EMPLOYEE -> buildEmployeeDashboard();
    }
  }

  private void buildAdminDashboard() {
    getChildren()
        .addAll(
            createStatistics(), createDemoNotice(), createAdminActions(), createNewHiresSection());
  }

  private void buildEmployeeDashboard() {
    getChildren().addAll(createEmployeeActions(), createNewHiresSection());
  }

  private HBox createStatistics() {
    var cards =
        new HBox(
            12,
            new StatCard("Total employees", "75", "Full-time employees"),
            new StatCard("Divisions", "5", "Across the company"),
            new StatCard("Job titles", "12", "Active positions"),
            new StatCard("New hires", "4", "This month"));

    for (var card : cards.getChildren()) {
      HBox.setHgrow(card, Priority.ALWAYS);
    }

    return cards;
  }

  private Label createDemoNotice() {
    var notice = new Label("Dashboard statistics are demonstration data.");

    notice.setStyle(
        """
        -fx-font-size: 12px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    return notice;
  }

  private VBox createAdminActions() {
    var section = createSection("Quick actions");

    var actions = new FlowPane(12, 12);

    actions
        .getChildren()
        .addAll(
            new ActionButton(
                "Add employee", ActionButton.Variant.PRIMARY, () -> navigate(Route.ADD_EMPLOYEE)),
            new ActionButton(
                "Search employees",
                ActionButton.Variant.SECONDARY,
                () -> navigate(Route.EMPLOYEES)),
            new ActionButton(
                "Adjust salaries",
                ActionButton.Variant.SECONDARY,
                () -> navigate(Route.SALARY_MANAGEMENT)),
            new ActionButton(
                "View reports", ActionButton.Variant.SECONDARY, () -> navigate(Route.REPORTS)));

    section.getChildren().add(actions);

    return section;
  }

  private VBox createEmployeeActions() {
    var section = createSection("Your workspace");

    var description = new Label("Access your employee information and pay statements.");

    description.setWrapText(true);

    description.setStyle(
        """
        -fx-font-size: 13px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    var actions = new FlowPane(12, 12);

    actions
        .getChildren()
        .addAll(
            new ActionButton(
                "Personal information",
                ActionButton.Variant.PRIMARY,
                () -> navigate(Route.PERSONAL_INFORMATION)),
            new ActionButton(
                "Pay statement history",
                ActionButton.Variant.SECONDARY,
                () -> navigate(Route.PAY_HISTORY)));

    section.getChildren().addAll(description, actions);

    return section;
  }

  private VBox createNewHiresSection() {
    var section = createSection("Recent hires");

    var description = new Label("View employees who recently joined Company Z.");

    description.setWrapText(true);

    description.setStyle(
        """
        -fx-font-size: 13px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    var button =
        new ActionButton(
            "View new hires", ActionButton.Variant.SECONDARY, () -> navigate(Route.NEW_HIRES));

    section.getChildren().addAll(description, button);

    return section;
  }

  private VBox createSection(String title) {
    var titleLabel = new Label(title);

    titleLabel.setStyle(
        """
        -fx-font-size: 18px;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_PRIMARY));

    var section = new VBox(16, titleLabel);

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

  private void navigate(Route route) {
    if (!route.isAccessibleBy(role)) {
      throw new IllegalArgumentException("Route is not accessible: " + route);
    }

    onNavigate.accept(route);
  }
}
