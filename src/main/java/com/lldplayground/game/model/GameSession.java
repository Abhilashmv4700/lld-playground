package com.lldplayground.game.model;

import java.util.ArrayList;
import java.util.List;

public class GameSession {
    private final String roomId;
    private Player player1;
    private Player player2;
    private int turnNumber;
    private final List<String> logs;
    private boolean isGameOver;
    private String winnerName;

    public GameSession(String roomId, String player1Name) {
        this.roomId = roomId;
        this.player1 = new Player(player1Name);
        this.player2 = null;
        this.turnNumber = 1;
        this.logs = new ArrayList<>();
        this.isGameOver = false;
        this.winnerName = null;
        this.logs.add("Lobby created. Waiting for Player 2...");
    }

    public void joinPlayer2(String player2Name) {
        this.player2 = new Player(player2Name);
        this.logs.add(player2Name + " has joined the duel!");
        this.logs.add("Duel begins! Turn " + turnNumber);
    }

    public synchronized void submitAction(String playerName, ActionType action) {
        if (isGameOver) return;

        if (player1.getName().equals(playerName)) {
            player1.setSelectedAction(action);
        } else if (player2 != null && player2.getName().equals(playerName)) {
            player2.setSelectedAction(action);
        }

        // If both players made their moves, resolve the turn!
        if (player1.hasMadeMove() && player2 != null && player2.hasMadeMove()) {
            resolveTurn();
        }
    }

    private void resolveTurn() {
        logs.add("--- Resolving Turn " + turnNumber + " ---");

        ActionType p1Act = player1.getSelectedAction();
        ActionType p2Act = player2.getSelectedAction();

        // 1. Deduct mana costs (if enough, otherwise fail action)
        boolean p1Success = true;
        if (player1.getMana() < p1Act.getManaCost()) {
            logs.add(player1.getName() + " attempted to cast " + p1Act.getDisplayName() + " but did not have enough mana!");
            p1Success = false;
        } else {
            player1.setMana(player1.getMana() - p1Act.getManaCost());
        }

        boolean p2Success = true;
        if (player2.getMana() < p2Act.getManaCost()) {
            logs.add(player2.getName() + " attempted to cast " + p2Act.getDisplayName() + " but did not have enough mana!");
            p2Success = false;
        } else {
            player2.setMana(player2.getMana() - p2Act.getManaCost());
        }

        // 2. Resolve Shields first so they absorb damage
        if (p1Success && p1Act == ActionType.SHIELD) {
            player1.setShield(p1Act.getShield());
            logs.add(player1.getName() + " cast " + p1Act.getDisplayName() + " (+30 Shield).");
        }
        if (p2Success && p2Act == ActionType.SHIELD) {
            player2.setShield(p2Act.getShield());
            logs.add(player2.getName() + " cast " + p2Act.getDisplayName() + " (+30 Shield).");
        }

        // 3. Resolve Utility/Heal/Steal
        if (p1Success) {
            if (p1Act == ActionType.MEDITATE) {
                player1.setMana(player1.getMana() + 25);
                player1.setHp(player1.getHp() + 10);
                logs.add(player1.getName() + " meditated (+25 Mana, +10 HP).");
            } else if (p1Act == ActionType.SPELLSTEAL) {
                int stealAmount = Math.min(15, player2.getMana());
                player2.setMana(player2.getMana() - stealAmount);
                player1.setMana(player1.getMana() + stealAmount);
                logs.add(player1.getName() + " cast Spellsteal, draining " + stealAmount + " mana from " + player2.getName() + ".");
            }
        }

        if (p2Success) {
            if (p2Act == ActionType.MEDITATE) {
                player2.setMana(player2.getMana() + 25);
                player2.setHp(player2.getHp() + 10);
                logs.add(player2.getName() + " meditated (+25 Mana, +10 HP).");
            } else if (p2Act == ActionType.SPELLSTEAL) {
                int stealAmount = Math.min(15, player1.getMana());
                player1.setMana(player1.getMana() - stealAmount);
                player2.setMana(player2.getMana() + stealAmount);
                logs.add(player2.getName() + " cast Spellsteal, draining " + stealAmount + " mana from " + player1.getName() + ".");
            }
        }

        // 4. Calculate Damages
        int p1DamageDealt = (p1Success && p1Act.getDamage() > 0) ? p1Act.getDamage() : 0;
        int p2DamageDealt = (p2Success && p2Act.getDamage() > 0) ? p2Act.getDamage() : 0;

        if (p1DamageDealt > 0) {
            logs.add(player1.getName() + " cast " + p1Act.getDisplayName() + " for " + p1DamageDealt + " base damage.");
        }
        if (p2DamageDealt > 0) {
            logs.add(player2.getName() + " cast " + p2Act.getDisplayName() + " for " + p2DamageDealt + " base damage.");
        }

        // Apply to Player 1 (absorbing with shield first)
        if (p2DamageDealt > 0) {
            int absorbed = Math.min(player1.getShield(), p2DamageDealt);
            player1.setShield(player1.getShield() - absorbed);
            int finalDamage = p2DamageDealt - absorbed;
            player1.setHp(player1.getHp() - finalDamage);
            logs.add(player1.getName() + " took " + finalDamage + " damage (shield absorbed " + absorbed + "). Current HP: " + player1.getHp());
        }

        // Apply to Player 2 (absorbing with shield first)
        if (p1DamageDealt > 0) {
            int absorbed = Math.min(player2.getShield(), p1DamageDealt);
            player2.setShield(player2.getShield() - absorbed);
            int finalDamage = p1DamageDealt - absorbed;
            player2.setHp(player2.getHp() - finalDamage);
            logs.add(player2.getName() + " took " + finalDamage + " damage (shield absorbed " + absorbed + "). Current HP: " + player2.getHp());
        }

        // 5. Natural turn end mana restoration (+10 mana)
        player1.setMana(player1.getMana() + 10);
        player2.setMana(player2.getMana() + 10);
        logs.add("Both players naturally restored +10 Mana at the end of the turn.");

        // 6. Reset shield and selections
        player1.resetTurn();
        player2.resetTurn();

        // 7. Check Game Over
        if (player1.getHp() <= 0 && player2.getHp() <= 0) {
            isGameOver = true;
            winnerName = "Draw";
            logs.add("DUEL OVER! Both sorcerers collapsed simultaneously. It's a DRAW!");
        } else if (player1.getHp() <= 0) {
            isGameOver = true;
            winnerName = player2.getName();
            logs.add("DUEL OVER! " + player2.getName() + " wins the duel!");
        } else if (player2.getHp() <= 0) {
            isGameOver = true;
            winnerName = player1.getName();
            logs.add("DUEL OVER! " + player1.getName() + " wins the duel!");
        } else {
            turnNumber++;
            logs.add("Get ready! Turn " + turnNumber);
        }
    }

    public String getRoomId() {
        return roomId;
    }

    public Player getPlayer1() {
        return player1;
    }

    public Player getPlayer2() {
        return player2;
    }

    public int getTurnNumber() {
        return turnNumber;
    }

    public List<String> getLogs() {
        return logs;
    }

    public boolean isGameOver() {
        return isGameOver;
    }

    public String getWinnerName() {
        return winnerName;
    }
}
