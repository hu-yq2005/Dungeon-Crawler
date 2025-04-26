package com.comp301.a08dungeon.model;

import com.comp301.a08dungeon.model.board.*;
import com.comp301.a08dungeon.model.pieces.CollisionResult;
import com.comp301.a08dungeon.model.pieces.Piece;
import java.util.ArrayList;
import java.util.List;

public class ModelImpl implements Model {
  private final List<Observer> observers;
  private final Board board;
  private STATUS status;
  private int curScore;
  private int highScore;
  private int level;

  public ModelImpl(int width, int height) {
    this.board = new BoardImpl(width, height);
    this.observers = new ArrayList<>();
    this.curScore = 0;
    this.highScore = 0;
    this.level = 0;
    this.status = STATUS.END_GAME;
  }

  public ModelImpl(Board board) {
    this.board = board;
    this.observers = new ArrayList<>();
    this.curScore = 0;
    this.highScore = 0;
    this.level = 0;
    this.status = STATUS.IN_PROGRESS;
  }

  @Override
  public int getWidth() {
    return board.getWidth();
  }

  @Override
  public int getHeight() {
    return board.getHeight();
  }

  @Override
  public Piece get(Posn p) {
    return board.get(p);
  }

  @Override
  public int getCurScore() {
    return curScore;
  }

  @Override
  public int getHighScore() {
    return highScore;
  }

  @Override
  public int getLevel() {
    return level;
  }

  @Override
  public STATUS getStatus() {
    return status;
  }

  @Override
  public void startGame() {
    curScore = 0;
    level = 1;
    status = STATUS.IN_PROGRESS;
    board.init(level + 1, 2, 2); // enemies, treasures, walls
    notifyObservers();
  }

  @Override
  public void endGame() {
    status = STATUS.END_GAME;
    if (curScore > highScore) {
      highScore = curScore;
    }
    notifyObservers();
  }

  @Override
  public void moveUp() {
    moveHelper(-1, 0);
  }

  @Override
  public void moveDown() {
    moveHelper(1, 0);
  }

  @Override
  public void moveLeft() {
    moveHelper(0, -1);
  }

  @Override
  public void moveRight() {
    moveHelper(0, 1);
  }

  private void moveHelper(int drow, int dcol) {
    if (status != STATUS.IN_PROGRESS) {
      notifyObservers();
      return;
    }

    CollisionResult result = board.moveHero(drow, dcol);
    curScore += result.getPoints();

    switch (result.getResults()) {
      case GAME_OVER:
        endGame();
        break;
      case NEXT_LEVEL:
        level++;
        try {
          board.init(level + 1, 2, 2);
        } catch (IllegalArgumentException e) {
          endGame();
        }
        break;
      case CONTINUE:
        break;
    }

    notifyObservers();
  }

  @Override
  public void addObserver(Observer o) {
    if (o != null && !observers.contains(o)) {
      observers.add(o);
    }
  }

  private void notifyObservers() {
    for (Observer o : observers) {
      o.update();
    }
  }
}
