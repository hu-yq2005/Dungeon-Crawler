package com.comp301.a08dungeon.view;

import com.comp301.a08dungeon.controller.Controller;
import com.comp301.a08dungeon.model.Model;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class TitleScreenView implements FXComponent {

    private final Controller controller;
    private final Model model;

    public TitleScreenView(Controller controller, Model model) {
        this.controller = controller;
        this.model = model;
    }

    @Override
    public Parent render() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #e08583;");

        // 中央内容
        VBox center = new VBox(20);
        center.setAlignment(Pos.CENTER);

        Label title = new Label("Dungeon Crawler");
        title.setStyle("-fx-font-size: 40px; -fx-font-weight: bold; -fx-text-fill: #9bccd4;");

        Label highScore = new Label("High Score: " + model.getHighScore());
        highScore.setStyle("-fx-font-size: 24px; -fx-text-fill: #ffffff;");

        Label lastScore = new Label("Last Score: " + model.getCurScore());
        lastScore.setStyle("-fx-font-size: 24px; -fx-text-fill: #ffffff;");

        Button start = new Button("Start Game");
        start.getStyleClass().add("title-button");
        start.setFocusTraversable(false); // 禁用按钮焦点
        start.setOnAction(e -> controller.startGame());

        center.getChildren().addAll(title, highScore, lastScore, start);
        root.setCenter(center);

        // 底部署名
        Label signature = new Label("By Yanqiu Hu");
        signature.setStyle("-fx-font-size: 18px; -fx-text-fill: #040303;");
        BorderPane.setMargin(signature, new Insets(10));
        BorderPane.setAlignment(signature, Pos.CENTER_RIGHT);
        root.setBottom(signature);

        return root;
    }
}
