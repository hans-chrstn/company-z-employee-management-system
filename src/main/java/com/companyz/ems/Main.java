package com.companyz.ems;

import com.companyz.ems.ui.layout.AppShell;
import com.companyz.ems.ui.navigation.Navigator;
import com.companyz.ems.ui.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public final class Main extends Application {

  @Override
  public void start(Stage stage) {
    var scene = new Scene(new StackPane(), 1280, 800);
    var navigator = new Navigator(scene);

    var login =
        new LoginView((username, password) -> {
          // Temporary UI prototype
          // TODO: Authenticate through AuthenticationService.
          navigator.navigate(new AppShell());
        });

    navigator.navigate(login);

    stage.setTitle("Company Z - Employee Management System");
    stage.setMinWidth(960);
    stage.setMinHeight(600);
    stage.setScene(scene);
    stage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
