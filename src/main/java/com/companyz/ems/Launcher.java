package com.companyz.ems;

import java.nio.file.Path;

public final class Launcher {

  private Launcher() {}

  public static void main(String[] args) {

    if (Boolean.getBoolean("companyz.packaged")) {

      var configuration =
          Path.of(System.getProperty("user.home"), ".companyz", "database.properties");

      System.setProperty("companyz.config.path", configuration.toString());
    }

    Main.main(args);
  }
}
