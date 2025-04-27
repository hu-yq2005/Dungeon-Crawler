package com.comp301.a08dungeon.controller;

import com.comp301.a08dungeon.model.Model;

public class ControllerImpl implements Controller {
    private final Model model;

    public ControllerImpl(Model model) {
        this.model = model;
    }

    @Override
    public void moveUp() {
    if (model.getStatus() == Model.STATUS.IN_PROGRESS) {
      model.moveUp();
        }
    }

    @Override
    public void moveDown() {
    if (model.getStatus() == Model.STATUS.IN_PROGRESS) {
      model.moveDown();
        }
    }

    @Override
    public void moveLeft() {
    if (model.getStatus() == Model.STATUS.IN_PROGRESS) {
      model.moveLeft();
        }
    }

    @Override
    public void moveRight() {
    if (model.getStatus() == Model.STATUS.IN_PROGRESS) {
      model.moveRight();
        }
    }

    @Override
    public void startGame() {
        if (model.getStatus() == Model.STATUS.END_GAME) {}
        model.startGame();
    }
}
