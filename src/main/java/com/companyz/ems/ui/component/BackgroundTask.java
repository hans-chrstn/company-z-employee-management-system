package com.companyz.ems.ui.component;

import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javafx.concurrent.Task;

public final class BackgroundTask {

  private BackgroundTask() {}

  public static <T> void run(
      Callable<T> operation, Consumer<T> onSuccess, Consumer<Throwable> onFailure) {

    Task<T> task =
        new Task<>() {

          @Override
          protected T call() throws Exception {

            return operation.call();
          }
        };

    task.setOnSucceeded(event -> onSuccess.accept(task.getValue()));

    task.setOnFailed(event -> onFailure.accept(task.getException()));

    var thread = new Thread(task, "companyz-setup");

    thread.setDaemon(true);

    thread.start();
  }
}
