package com.lldplayground.game.model;

public enum ActionType {
    FIREBALL("Fireball", 20, 25, 0, "Deals 25 damage. Cost: 20 Mana."),
    LIGHTNING("Lightning Bolt", 40, 45, 0, "Deals 45 damage. Cost: 40 Mana."),
    SHIELD("Ice Shield", 15, 0, 30, "Adds 30 shield. Cost: 15 Mana."),
    MEDITATE("Meditate", 0, 0, 0, "Restores 25 Mana and 10 HP. Cost: 0 Mana."),
    SPELLSTEAL("Spellsteal", 10, 0, 0, "Steals 15 mana from opponent. Cost: 10 Mana."),
    ULTIMATE("Abyssal Blast", 80, 75, 0, "Deals 75 damage. Cost: 80 Mana.");

    private final String displayName;
    private final int manaCost;
    private final int damage;
    private final int shield;
    private final String description;

    ActionType(String displayName, int manaCost, int damage, int shield, String description) {
        this.displayName = displayName;
        this.manaCost = manaCost;
        this.damage = damage;
        this.shield = shield;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getManaCost() {
        return manaCost;
    }

    public int getDamage() {
        return damage;
    }

    public int getShield() {
        return shield;
    }

    public String getDescription() {
        return description;
    }
}
