package com.comp301.a08dungeon.view;

import com.comp301.a08dungeon.controller.Controller;
import com.comp301.a08dungeon.controller.ControllerImpl;
import com.comp301.a08dungeon.model.Model;
import com.comp301.a08dungeon.model.ModelImpl;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class AppLauncher extends Application {
  @Override
  public void start(Stage stage) {
      Model model = new ModelImpl(12,12);
      Controller controller = new ControllerImpl(model);
      stage.setTitle( "Yanqiu Hu's Dungeon Crawler");
      View view = new View(controller,model);

      Scene scene = new Scene(view.render(),350,450);
      scene.getStylesheets().add("dungeon.css");
      stage.setScene(scene);
      stage.show();
  }
}
