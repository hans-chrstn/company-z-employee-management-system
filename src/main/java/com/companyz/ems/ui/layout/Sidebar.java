package com.companyz.ems.ui.layout;

import com.companyz.ems.security.Role;
import com.companyz.ems.security.UserSession;
import com.companyz.ems.ui.animation.Motion;
import com.companyz.ems.ui.icon.Icon;
import com.companyz.ems.ui.icon.IconView;
import com.companyz.ems.ui.navigation.Route;
import com.companyz.ems.ui.theme.Theme;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public final class Sidebar extends VBox {

  private static final double SIDEBAR_WIDTH = 248;
  private static final double ROW_HEIGHT = 42;
  private static final double ROW_GAP = 4;

  private final UserSession session;

  private final Consumer<Route> onNavigate;
  private final Runnable onSignOut;

  private final List<Route> routes;

  private final Map<Route, Button> navigationButtons = new EnumMap<>(Route.class);

  private final Region selectionIndicator = new Region();

  private Route activePage = Route.DASHBOARD;

  private Timeline selectionAnimation;

  public Sidebar(UserSession session, Consumer<Route> onNavigate, Runnable onSignOut) {
    this.session = Objects.requireNonNull(session);

    this.onNavigate = Objects.requireNonNull(onNavigate);

    this.onSignOut = Objects.requireNonNull(onSignOut);

    routes =
        Arrays.stream(Route.values())
            .filter(route -> route.isAccessibleBy(session.role()))
            .toList();

    configureLayout();

    var spacer = new Region();

    VBox.setVgrow(spacer, Priority.ALWAYS);

    getChildren()
        .addAll(
            createBrand(),
            createDivider(),
            createNavigation(),
            spacer,
            createDivider(),
            createAccountSection());

    refreshNavigationStyles();

    moveIndicator(false);
  }

  private void configureLayout() {
    setMinWidth(SIDEBAR_WIDTH);
    setPrefWidth(SIDEBAR_WIDTH);
    setMaxWidth(SIDEBAR_WIDTH);

    setPadding(new Insets(Theme.SPACE_5, Theme.SPACE_3, Theme.SPACE_4, Theme.SPACE_3));

    setSpacing(Theme.SPACE_4);
    setFillWidth(true);

    setStyle(
        """
        -fx-background-color: %s;
        -fx-border-color: transparent %s
            transparent transparent;
        -fx-border-width: 0 1px 0 0;
        """
            .formatted(Theme.SURFACE, Theme.BORDER));
  }

  private HBox createBrand() {
    var mark = new Label("Z");

    mark.setAlignment(Pos.CENTER);

    mark.setMinSize(38, 38);
    mark.setPrefSize(38, 38);
    mark.setMaxSize(38, 38);

    mark.setStyle(
        """
        -fx-background-color: %s;
        -fx-background-radius: 8px;
        -fx-text-fill: %s;
        -fx-font-size: 23px;
        -fx-font-weight: bold;
        """
            .formatted(Theme.PRIMARY, Theme.TEXT_ON_PRIMARY));

    var name = new Label("Company Z");

    name.setStyle(
        """
        -fx-font-size: 16px;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_PRIMARY));

    var description = new Label("Employee management");

    description.setStyle(
        """
        -fx-font-size: 11px;
        -fx-text-fill: %s;
        """
            .formatted(Theme.TEXT_SECONDARY));

    var identity = new VBox(Theme.SPACE_1, name, description);

    var brand = new HBox(Theme.SPACE_3, mark, identity);

    brand.setAlignment(Pos.CENTER_LEFT);

    brand.setPadding(new Insets(Theme.SPACE_1, Theme.SPACE_2, Theme.SPACE_1, Theme.SPACE_2));

    return brand;
  }

  private StackPane createNavigation() {
    var buttons = new VBox(ROW_GAP);

    buttons.setFillWidth(true);

    for (var route : routes) {
      var button =
          createNavigationButton(route.getTitle(), iconFor(route), () -> onNavigate.accept(route));

      navigationButtons.put(route, button);

      button
          .hoverProperty()
          .addListener((observable, previous, current) -> updateNavigationStyle(route, button));

      button
          .pressedProperty()
          .addListener((observable, previous, current) -> updateNavigationStyle(route, button));

      button
          .focusedProperty()
          .addListener((observable, previous, current) -> updateNavigationStyle(route, button));

      buttons.getChildren().add(button);
    }

    configureIndicator();

    var indicatorLayer = new Pane(selectionIndicator);

    indicatorLayer.setMouseTransparent(true);

    indicatorLayer
        .widthProperty()
        .addListener((observable, previous, current) ->
            selectionIndicator.resizeRelocate(0, 0, current.doubleValue(), ROW_HEIGHT));

    var navigation = new StackPane(indicatorLayer, buttons);

    navigation.setAlignment(Pos.TOP_LEFT);

    double height = routes.size() * ROW_HEIGHT + Math.max(0, routes.size() - 1) * ROW_GAP;

    navigation.setMinHeight(height);
    navigation.setPrefHeight(height);
    navigation.setMaxHeight(height);

    return navigation;
  }

  private void configureIndicator() {
    selectionIndicator.setManaged(false);
    selectionIndicator.setMouseTransparent(true);

    selectionIndicator.resize(0, ROW_HEIGHT);

    selectionIndicator.setStyle(
        """
        -fx-background-color: %s;
        -fx-background-radius: %dpx;
        """
            .formatted(Theme.PRIMARY_SUBTLE, Theme.RADIUS_MEDIUM));
  }

  private Button createNavigationButton(String title, Icon icon, Runnable action) {
    var button = new Button(title);

    button.setGraphic(new IconView(icon, Theme.TEXT_SECONDARY));

    button.setContentDisplay(ContentDisplay.LEFT);

    button.setGraphicTextGap(Theme.SPACE_3);

    button.setAlignment(Pos.CENTER_LEFT);

    button.setMinHeight(ROW_HEIGHT);
    button.setPrefHeight(ROW_HEIGHT);
    button.setMaxHeight(ROW_HEIGHT);

    button.setMaxWidth(Double.MAX_VALUE);

    button.setMnemonicParsing(false);
    button.setFocusTraversable(true);

    button.setOnAction(event -> action.run());

    return button;
  }

  private Icon iconFor(Route route) {
    return switch (route) {
      case DASHBOARD -> Icon.DASHBOARD;
      case EMPLOYEES -> Icon.USERS;
      case ADD_EMPLOYEE -> Icon.USER_PLUS;
      case SALARY_MANAGEMENT -> Icon.SALARY;
      case REPORTS -> Icon.REPORT;
      case NEW_HIRES -> Icon.CALENDAR;
      case PERSONAL_INFORMATION -> Icon.USER;
      case PAY_HISTORY -> Icon.RECEIPT;
    };
  }

  public void setActivePage(Route route) {
    Objects.requireNonNull(route);

    if (!routes.contains(route)) {
      throw new IllegalArgumentException("Route is not accessible: " + route);
    }

    if (route == activePage) {
      return;
    }

    activePage = route;

    refreshNavigationStyles();

    moveIndicator(true);
  }

  private void moveIndicator(boolean animate) {
    int index = routes.indexOf(activePage);

    if (index < 0) {
      return;
    }

    double target = index * (ROW_HEIGHT + ROW_GAP);

    selectionAnimation =
        Motion.translateY(
            selectionIndicator,
            target,
            animate ? Motion.NAVIGATION : Duration.ZERO,
            selectionAnimation);
  }

  private void refreshNavigationStyles() {
    navigationButtons.forEach(this::updateNavigationStyle);
  }

  private void updateNavigationStyle(Route route, Button button) {
    boolean active = route == activePage;

    applyButtonStyle(button, active);

    button.setAccessibleHelp(active ? "Current page" : "");
  }

  private void applyButtonStyle(Button button, boolean active) {
    String background = "transparent";

    if (button.isPressed()) {
      background = active ? Theme.PRIMARY_SUBTLE : Theme.SURFACE_PRESSED;
    } else if (!active && button.isHover()) {
      background = Theme.SURFACE_MUTED;
    }

    var foreground = active ? Theme.PRIMARY : Theme.TEXT_SECONDARY;

    var border = button.isFocused() ? Theme.FOCUS : "transparent";

    button.setStyle(
        """
        -fx-background-color: %s;
        -fx-background-insets: 0;
        -fx-background-radius: %dpx;

        -fx-border-color: %s;
        -fx-border-width: 1.5px;
        -fx-border-radius: %dpx;

        -fx-text-fill: %s;
        -fx-font-size: %dpx;
        -fx-font-weight: %s;

        -fx-padding: 0 %dpx;
        -fx-cursor: hand;
        """
            .formatted(
                background,
                Theme.RADIUS_MEDIUM,
                border,
                Theme.RADIUS_MEDIUM,
                foreground,
                Theme.FONT_LABEL,
                active ? "bold" : "normal",
                Theme.SPACE_3));

    if (button.getGraphic() instanceof IconView icon) {
      icon.setColor(foreground);
    }
  }

  private VBox createAccountSection() {
    var reducedMotion = new CheckBox("Reduce motion");

    reducedMotion.setSelected(Motion.isReducedMotion());

    reducedMotion.setStyle(
        """
        -fx-font-size: %dpx;
        -fx-text-fill: %s;
        """
            .formatted(Theme.FONT_CAPTION, Theme.TEXT_SECONDARY));

    reducedMotion
        .selectedProperty()
        .addListener((observable, previous, current) -> {
          Motion.setReducedMotion(current);

          if (current) {
            moveIndicator(false);
          }
        });

    var motionSetting = new HBox(reducedMotion);

    motionSetting.setPadding(
        new Insets(Theme.SPACE_1, Theme.SPACE_2, Theme.SPACE_1, Theme.SPACE_2));

    var signOut = createNavigationButton("Sign out", Icon.LOG_OUT, onSignOut);

    signOut
        .hoverProperty()
        .addListener((observable, previous, current) -> applyButtonStyle(signOut, false));

    signOut
        .pressedProperty()
        .addListener((observable, previous, current) -> applyButtonStyle(signOut, false));

    signOut
        .focusedProperty()
        .addListener((observable, previous, current) -> applyButtonStyle(signOut, false));

    applyButtonStyle(signOut, false);

    return new VBox(Theme.SPACE_2, createAccountIdentity(), motionSetting, signOut);
  }

  private HBox createAccountIdentity() {
    boolean admin = session.role() == Role.HR_ADMIN;

    var avatar = new Label(admin ? "HR" : "EM");

    avatar.setAlignment(Pos.CENTER);

    avatar.setMinSize(36, 36);
    avatar.setPrefSize(36, 36);
    avatar.setMaxSize(36, 36);

    avatar.setStyle(
        """
        -fx-background-color: %s;
        -fx-background-radius: 18px;
        -fx-text-fill: %s;
        -fx-font-size: 12px;
        -fx-font-weight: bold;
        """
            .formatted(Theme.SURFACE_PRESSED, Theme.TEXT_SECONDARY));

    var username = new Label(session.username());

    username.setStyle(
        """
        -fx-font-size: %dpx;
        -fx-font-weight: bold;
        -fx-text-fill: %s;
        """
            .formatted(Theme.FONT_LABEL, Theme.TEXT_PRIMARY));

    var role = new Label(admin ? "HR administrator" : "General employee");

    role.setStyle(
        """
        -fx-font-size: %dpx;
        -fx-text-fill: %s;
        """
            .formatted(Theme.FONT_CAPTION, Theme.TEXT_SECONDARY));

    var identity = new VBox(Theme.SPACE_1, username, role);

    var account = new HBox(Theme.SPACE_3, avatar, identity);

    account.setAlignment(Pos.CENTER_LEFT);

    account.setPadding(new Insets(Theme.SPACE_2, Theme.SPACE_2, Theme.SPACE_2, Theme.SPACE_2));

    return account;
  }

  private Region createDivider() {
    var divider = new Region();

    divider.setMinHeight(1);
    divider.setPrefHeight(1);
    divider.setMaxHeight(1);

    divider.setStyle(
        """
        -fx-background-color: %s;
        """
            .formatted(Theme.BORDER));

    return divider;
  }
}
