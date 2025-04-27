package com.comp301.a08dungeon.view;

import com.comp301.a08dungeon.controller.Controller;
import com.comp301.a08dungeon.model.Model;
import com.comp301.a08dungeon.model.board.Posn;
import com.comp301.a08dungeon.model.pieces.Piece;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class GameView implements FXComponent {
    private final Controller controller;
    private final Model model;

    public GameView(Controller controller, Model model) {
        this.controller = controller;
        this.model = model;
    }

    @Override
    public Parent render() {
        // 主容器
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #7a667b;");

        // 分数标签
        Label scoreLabel = new Label("Score: " + model.getCurScore());
        scoreLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: white;");

        // 游戏棋盘
        GridPane grid = createGameGrid();

        // 控制按钮
        HBox controls = createControlButtons();

        // 组合组件
        root.getChildren().addAll(scoreLabel, grid, controls);
        return root;
    }

    private GridPane createGameGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(0);
        grid.setVgap(0);
        grid.setAlignment(Pos.CENTER);

        for (int row = 0; row < model.getHeight(); row++) {
            for (int col = 0; col < model.getWidth(); col++) {
                StackPane cell = createCell(new Posn(row, col));
                grid.add(cell, col, row);
            }
        }
        return grid;
    }

    private StackPane createCell(Posn pos) {
        StackPane cell = new StackPane();
        cell.setPrefSize(50, 50);
        cell.setStyle("-fx-background-color: #e08583;");

        Piece piece = model.get(pos);
        if (piece != null) {
            try {
                ImageView image = new ImageView(new Image(piece.getResourcePath()));
                image.setFitWidth(40);
                image.setFitHeight(40);
                cell.getChildren().add(image);
            } catch (Exception e) {
                Label fallback = new Label(piece.getName().substring(0, 1));
                fallback.setStyle("-fx-font-size: 20px; -fx-text-fill: #ffffff;");
                cell.getChildren().add(fallback);
            }
        }
        return cell;
    }

    private HBox createControlButtons() {
        // 创建方向按钮
        Button up = createButton("↑", controller::moveUp);
        Button down = createButton("↓", controller::moveDown);
        Button left = createButton("←", controller::moveLeft);
        Button right = createButton("→", controller::moveRight);

        // 使用网格布局更精确控制位置
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);

        // 第一行：上按钮
        grid.add(up, 1, 0);    // Column 1, Row 0

        // 第二行：左 + 下 + 右
        grid.add(left, 0, 1);  // Column 0, Row 1
        grid.add(down, 1, 1);  // Column 1, Row 1
        grid.add(right, 2, 1); // Column 2, Row 1

        return new HBox(grid); // 将网格布局包装在HBox中保持居中
    }

    private Button createButton(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("control-button");
        button.setMinSize(60, 60);
        button.setOnAction(e -> action.run());
        button.setFocusTraversable(false);
        return button;
    }
}
