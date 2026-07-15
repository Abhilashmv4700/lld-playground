package com.lldplayground.game.model;

public class Player {
    private String name;
    private int hp;
    private int mana;
    private int shield;
    private ActionType selectedAction;

    public Player(String name) {
        this.name = name;
        this.hp = 100;
        this.mana = 20; // Start with 20 mana
        this.shield = 0;
        this.selectedAction = null;
    }

    public String getName() {
        return name;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = Math.max(0, Math.min(100, hp));
    }

    public int getMana() {
        return mana;
    }

    public void setMana(int mana) {
        this.mana = Math.max(0, Math.min(100, mana));
    }

    public int getShield() {
        return shield;
    }

    public void setShield(int shield) {
        this.shield = Math.max(0, shield);
    }

    public ActionType getSelectedAction() {
        return selectedAction;
    }

    public void setSelectedAction(ActionType selectedAction) {
        this.selectedAction = selectedAction;
    }

    public boolean hasMadeMove() {
        return selectedAction != null;
    }

    public void resetTurn() {
        this.selectedAction = null;
        this.shield = 0; // Shield breaks at the end of the turn
    }
}
