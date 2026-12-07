package com.lcs.daruma.character.model;

/** The three coded habits; the name in Portuguese is what a refusal or a screen says. */
public enum Habit {
    SLEEP("sono"),
    TRAINING("treino"),
    READING("leitura");

    private final String label;

    Habit(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
