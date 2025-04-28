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

        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #7a667b;");


        Label scoreLabel = new Label("Score: " + model.getCurScore());
        scoreLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: white;");


        GridPane grid = createGameGrid();


        HBox controls = createControlButtons();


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

        Button up = createButton("↑", controller::moveUp);
        Button down = createButton("↓", controller::moveDown);
        Button left = createButton("←", controller::moveLeft);
        Button right = createButton("→", controller::moveRight);

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);


        grid.add(up, 30, 0);    // Column 30, Row 0
        grid.add(left, 29, 1);  // Column 29, Row 1
        grid.add(down, 30, 1);  // Column 30, Row 1
        grid.add(right, 31, 1); // Column 31, Row 1

        return new HBox(grid);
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
