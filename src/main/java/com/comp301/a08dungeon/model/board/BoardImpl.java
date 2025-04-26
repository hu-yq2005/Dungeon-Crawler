package com.comp301.a08dungeon.model.board;

import com.comp301.a08dungeon.model.Model;
import com.comp301.a08dungeon.model.pieces.*;

import java.util.*;

public class BoardImpl implements Board {
  private final Piece[][] board;
  private Hero hero;
  private Exit exit;
  private final List<Enemy> enemies;
  private final int width;
  private final int height;
  private final Random random;

  public BoardImpl(int width, int height) {
    this.width = width;
    this.height = height;
    this.board = new Piece[height][width];
    this.enemies = new ArrayList<>();
    this.random = new Random();
  }

  public BoardImpl(Piece[][] board) {
    this.board = board;
    this.width = board[0].length;
    this.height = board.length;
    this.enemies = new ArrayList<>();
    this.random = new Random();
    scanBoardForPieces();
  }

  private void scanBoardForPieces() {
    for (int row = 0; row < height; row++) {
      for (int col = 0; col < width; col++) {
        Piece piece = board[row][col];
        if (piece instanceof Hero) {
          this.hero = (Hero) piece;
        } else if (piece instanceof Exit) {
          this.exit = (Exit) piece;
        } else if (piece instanceof Enemy) {
          this.enemies.add((Enemy) piece);
        }
      }
    }
  }

  @Override
  public void init(int enemies, int treasures, int walls) {
    // Clear the board
    for (int row = 0; row < height; row++) {
      for (int col = 0; col < width; col++) {
        board[row][col] = null;
      }
    }
    this.enemies.clear();
    this.hero = null;
    this.exit = null;

    // Check if there's enough space
    int totalPieces = enemies + treasures + walls + 2; // +2 for hero and exit
    if (totalPieces > width * height) {
      throw new IllegalArgumentException("Not enough space on the board for all pieces");
    }

    // Place hero
    placeRandomPiece(new Hero());

    // Place exit
    placeRandomPiece(new Exit());

    // Place enemies
    for (int i = 0; i < enemies; i++) {
      Enemy enemy = new Enemy();
      placeRandomPiece(enemy);
      this.enemies.add(enemy);
    }

    // Place treasures
    for (int i = 0; i < treasures; i++) {
      placeRandomPiece(new Treasure());
    }

    // Place walls
    for (int i = 0; i < walls; i++) {
      placeRandomPiece(new Wall());
    }
  }

  private void placeRandomPiece(Piece piece) {
    int row, col;
    do {
      row = random.nextInt(height);
      col = random.nextInt(width);
    } while (board[row][col] != null);

    set(piece, new Posn(row, col));
  }

  @Override
  public void set(Piece p, Posn newPos) {
    // Remove piece from its current position if it exists
    if (p.getPosn() != null) {
      Posn oldPos = p.getPosn();
      if (board[oldPos.getRow()][oldPos.getCol()] == p) {
        board[oldPos.getRow()][oldPos.getCol()] = null;
      }
    }

    // Set the piece at the new position
    board[newPos.getRow()][newPos.getCol()] = p;
    p.setPosn(newPos);

    // Update special piece references if needed
    if (p instanceof Hero) {
      this.hero = (Hero) p;
    } else if (p instanceof Exit) {
      this.exit = (Exit) p;
    } else if (p instanceof Enemy && !enemies.contains(p)) {
      enemies.add((Enemy) p);
    }
  }

  @Override
  public int getWidth() {
    return width;
  }

  @Override
  public int getHeight() {
    return height;
  }

  @Override
  public Piece get(Posn posn) {
    if (posn.getRow() < 0
        || posn.getRow() >= height
        || posn.getCol() < 0
        || posn.getCol() >= width) {
      return null;
    }
    return board[posn.getRow()][posn.getCol()];
  }

  @Override
  public CollisionResult moveHero(int drow, int dcol) {
    if (hero == null) {
      return new CollisionResult(0, CollisionResult.Result.CONTINUE);
    }

    Posn currentPos = hero.getPosn();
    int newRow = currentPos.getRow() + drow;
    int newCol = currentPos.getCol() + dcol;
    Posn newPos = new Posn(newRow, newCol);

    if (!isValidMove(hero, newRow, newCol)) {
      return new CollisionResult(0, CollisionResult.Result.CONTINUE);
    }

    Piece target = get(newPos);
    CollisionResult heroResult = hero.collide(target);

    if (target != null && !(target instanceof Exit)) {
      board[newRow][newCol] = null;
    }

    set(hero, newPos);

    if (heroResult.getResults() == CollisionResult.Result.GAME_OVER) {
      return heroResult;
    }

    List<Enemy> enemiesCopy = new ArrayList<>(enemies);
    for (Enemy enemy : enemiesCopy) {
      if (enemy.getPosn() == null || get(enemy.getPosn()) != enemy) {
        continue;
      }

      moveEnemy(enemy);

      if (hero == null) {
        return new CollisionResult(heroResult.getPoints(), CollisionResult.Result.GAME_OVER);
      }
    }

    for (Enemy enemy : enemiesCopy) {
      if (enemy.getPosn() != null && enemy.getPosn().equals(hero.getPosn())) {
        CollisionResult enemyResult = enemy.collide(hero);
        if (enemyResult.getResults() == CollisionResult.Result.GAME_OVER) {
          board[hero.getPosn().getRow()][hero.getPosn().getCol()] = null;
          hero.setPosn(null);
          hero = null;
          return new CollisionResult(
              heroResult.getPoints() + enemyResult.getPoints(), CollisionResult.Result.GAME_OVER);
        }
      }
    }

    return heroResult;
  }

  private void moveEnemy(Enemy enemy) {
    Posn current = enemy.getPosn();
    int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
    List<int[]> validMoves = new ArrayList<>();

    for (int[] d : dirs) {
      int nr = current.getRow() + d[0], nc = current.getCol() + d[1];
      if (isValidEnemyMove(enemy, nr, nc)) {
        validMoves.add(new int[] {nr, nc});
      }
    }

    if (validMoves.isEmpty()) return;

    int[] move = validMoves.get(random.nextInt(validMoves.size()));
    Posn newPos = new Posn(move[0], move[1]);
    Piece target = get(newPos);

    set(enemy, newPos);
    CollisionResult res = enemy.collide(target);

    if (target instanceof Hero) {
      hero = null;
    } else if (target != null
        && !(target instanceof Wall || target instanceof Exit || target instanceof Enemy)) {
      board[newPos.getRow()][newPos.getCol()] = null;
    }
  }

  private boolean isValidMove(Piece piece, int row, int col) {
    // Check bounds
    if (row < 0 || row >= height || col < 0 || col >= width) {
      return false;
    }

    // Check target piece
    Piece target = board[row][col];
    if (target instanceof Wall) {
      return false;
    }

    return true;
  }

  private boolean isValidEnemyMove(Enemy enemy, int row, int col) {
    // Check bounds
    if (row < 0 || row >= height || col < 0 || col >= width) {
      return false;
    }

    // Check target piece
    Piece target = board[row][col];
    if (target instanceof Wall || target instanceof Exit || target instanceof Enemy) {
      return false;
    }

    return true;
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    for (int row = 0; row < height; row++) {
      for (int col = 0; col < width; col++) {
        Piece piece = board[row][col];
        if (piece == null) {
          sb.append(".");
        } else if (piece instanceof Hero) {
          sb.append("H");
        } else if (piece instanceof Enemy) {
          sb.append("E");
        } else if (piece instanceof Treasure) {
          sb.append("T");
        } else if (piece instanceof Wall) {
          sb.append("W");
        } else if (piece instanceof Exit) {
          sb.append("X");
        }
        sb.append(" ");
      }
      sb.append("\n");
    }
    return sb.toString();
  }
}
