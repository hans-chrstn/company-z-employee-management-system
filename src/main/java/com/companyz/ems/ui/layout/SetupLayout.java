package com.companyz.ems.ui.layout;

import com.companyz.ems.ui.component.Ui;
import com.companyz.ems.ui.theme.Theme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public final class SetupLayout extends BorderPane {

  public SetupLayout(String step, VBox form) {

    setStyle("-fx-background-color: " + Theme.SURFACE + ";");

    setPadding(new Insets(Theme.SPACE_6, Theme.SPACE_8, Theme.SPACE_6, Theme.SPACE_8));

    var mark = new Label("Z");

    mark.setAlignment(Pos.CENTER);
    mark.setMinSize(40, 40);
    mark.setPrefSize(40, 40);
    mark.setMaxSize(40, 40);

    mark.setStyle(
        """
        -fx-background-color: %s;
        -fx-background-radius: 8px;
        -fx-text-fill: white;
        -fx-font-size: 24px;
        -fx-font-weight: bold;
        """
            .formatted(Theme.PRIMARY));

    var identity =
        new VBox(
            Theme.SPACE_1,
            Ui.label("Company Z", 16, Theme.TEXT_PRIMARY, true),
            Ui.caption("Employee management"));

    var spacer = new Region();

    HBox.setHgrow(spacer, Priority.ALWAYS);

    var branding = new HBox(Theme.SPACE_3, mark, identity, spacer, Ui.caption(step));

    branding.setAlignment(Pos.CENTER_LEFT);

    setTop(branding);

    form.setMaxWidth(420);
    form.setPrefWidth(420);
    form.setMinWidth(0);
    form.setMaxHeight(Region.USE_PREF_SIZE);

    var container = new StackPane(form);

    container.setPadding(new Insets(Theme.SPACE_6));

    container.setAlignment(Pos.CENTER);

    var scroll = new ScrollPane(container);

    scroll.setFitToWidth(true);
    scroll.setFitToHeight(true);

    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

    scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

    setCenter(scroll);
  }
}
