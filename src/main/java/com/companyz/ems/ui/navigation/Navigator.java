package com.companyz.ems.ui.navigation;

import com.companyz.ems.ui.theme.Styles;
import java.util.Objects;
import javafx.scene.Parent;
import javafx.scene.Scene;

public final class Navigator {

  private final Scene scene;

  public Navigator(Scene scene) {
    this.scene = Objects.requireNonNull(scene);

    Styles.install(scene);
  }

  public void navigate(Parent view) {
    scene.setRoot(Objects.requireNonNull(view));
  }
}
