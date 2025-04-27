package com.comp301.a08dungeon.view;

import com.comp301.a08dungeon.controller.Controller;
import com.comp301.a08dungeon.model.Model;
import com.comp301.a08dungeon.model.Observer;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class View implements FXComponent, Observer {
  private final Controller controller;
  private final Model model;
  private final Stage stage;

  public View(Controller controller, Model model, Stage stage) {
    this.controller = controller;
    this.model = model;
    this.stage = stage;
    model.addObserver(this);
  }

  @Override
  public Parent render() {
    VBox root = new VBox();
    root.setFocusTraversable(true);  // 允许根节点接收焦点
    root.requestFocus();             // 主动请求焦点

    if (model.getStatus() == Model.STATUS.END_GAME) {
      root.getChildren().add(new TitleScreenView(controller, model).render());
    } else {
      root.getChildren().add(new GameView(controller, model).render());
    }
    return root;
  }

  @Override
  public void update() {
    Platform.runLater(() -> {
      // 使用 stage 更新场景
      Scene scene = new Scene(render(), stage.getScene().getWidth(), stage.getScene().getHeight());
      scene.getStylesheets().add("dungeon.css");
      stage.setScene(scene);
    });
  }
}
