package com.comp301.a08dungeon.view;

import com.comp301.a08dungeon.controller.Controller;
import com.comp301.a08dungeon.model.Model;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.util.Duration;

public class TitleScreenView implements FXComponent {

  private final Controller controller;
  private final Model model;
  private Timeline colorTransition;
  private boolean isWhiteBackground = true;

  public TitleScreenView(Controller controller, Model model) {
    this.controller = controller;
    this.model = model;
  }

  @Override
  public Parent render() {
    BorderPane root = new BorderPane();
    root.setStyle("-fx-background-color: #e08583;");

    // 主内容区域容器 (顶部30%)
    StackPane topContainer = new StackPane();
    topContainer.prefWidthProperty().bind(root.widthProperty());
    topContainer.prefHeightProperty().bind(root.heightProperty().multiply(0.4));

    // 主内容VBox (居中)
    VBox center = new VBox(20); // 减少间距
    center.setAlignment(Pos.CENTER);
    center.setPadding(new Insets(20, 0, 0, 0)); // 顶部padding

    Label title = new Label("Dungeon Crawler");
    title.setStyle("-fx-font-size: 40px; -fx-font-weight: bold; -fx-text-fill: #9bccd4;");

    Label highScore = new Label("High Score: " + model.getHighScore());
    highScore.setStyle("-fx-font-size: 24px; -fx-text-fill: #ffffff;");

    Label lastScore = new Label("Last Score: " + model.getCurScore());
    lastScore.setStyle("-fx-font-size: 24px; -fx-text-fill: #ffffff;");

    Button start = new Button("Start Game");
    start.getStyleClass().add("title-button");
    start.setFocusTraversable(false);
    start.setOnAction(e -> {
      if (colorTransition != null) {
        colorTransition.stop();
      }
      controller.startGame();
    });

    Region spacer = new Region();
    VBox.setVgrow(spacer, Priority.ALWAYS);
    center.getChildren().addAll(title, highScore, lastScore, start, spacer);
    root.setTop(center);


    // 签名Label (右下角)
    Label signature = new Label("By Yanqiu Hu");
    signature.setStyle("-fx-font-size: 16px; -fx-text-fill: #040303;");
    StackPane.setAlignment(signature, Pos.BOTTOM_RIGHT);
    StackPane.setMargin(signature, new Insets(0, 20, 10, 0)); // 右20下10

    // 将内容添加到顶部容器
    topContainer.getChildren().addAll(center, signature);
    root.setTop(topContainer);

    HBox marginalContainer = new HBox();
    marginalContainer.setAlignment(Pos.CENTER);
    marginalContainer.prefWidthProperty().bind(root.widthProperty());
    marginalContainer.prefHeightProperty().bind(root.heightProperty().multiply(0.55));
    marginalContainer.setStyle("-fx-background-color: #e08583;");




    root.setCenter(marginalContainer);

    // 底部动画区域 (70%)
    HBox bottomContainer = new HBox();
    bottomContainer.setAlignment(Pos.CENTER);
    bottomContainer.prefWidthProperty().bind(root.widthProperty());
    bottomContainer.prefHeightProperty().bind(root.heightProperty().multiply(0.7));
    bottomContainer.setStyle("-fx-background-color: #ffffff;");




    root.setCenter(bottomContainer);

    // 动画设置
    colorTransition = new Timeline(
            new KeyFrame(Duration.seconds(3), new javafx.event.EventHandler<ActionEvent>() {
              @Override
              public void handle(ActionEvent event) {
                isWhiteBackground = !isWhiteBackground;
                if (isWhiteBackground) {
                  bottomContainer.setStyle("-fx-background-color: #ffffff;");

                } else {
                  bottomContainer.setStyle("-fx-background-color: #000000;");

                }
              }
            })
    );

    colorTransition.setCycleCount(Animation.INDEFINITE);
    colorTransition.play();

    return root;
  }
}