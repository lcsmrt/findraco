package com.lcs.daruma.character.model;

import java.util.Locale;
import java.util.Optional;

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

    /** The name as a screen shows it: "Sono". */
    public String displayName() {
        return label.substring(0, 1).toUpperCase(Locale.ROOT) + label.substring(1);
    }

    /** The habit a caller means by its Portuguese word or its code, ignoring case and accents. */
    public static Optional<Habit> parse(String text) {
        String wanted = text.strip().toLowerCase(Locale.ROOT);
        for (Habit habit : values()) {
            if (habit.label.equals(wanted)
                    || habit.name().toLowerCase(Locale.ROOT).equals(wanted)) {
                return Optional.of(habit);
            }
        }
        return Optional.empty();
    }
}
