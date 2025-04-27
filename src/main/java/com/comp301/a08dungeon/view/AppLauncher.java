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
        // 初始化 Model 和 Controller
        Model model = new ModelImpl(10, 10);
        Controller controller = new ControllerImpl(model);
        View view = new View(controller, model, stage);

        // 创建场景（不再绑定键盘事件）
        Scene scene = new Scene(view.render(), 800, 600);
        scene.getStylesheets().add("dungeon.css");

        // 窗口配置
        stage.setTitle("Dungeon Crawler");
        stage.setScene(scene);
        stage.show();
    }

}
