package com.lcs.daruma.profile.model;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;

/** The companion the player chose, stored as {@code cat} or {@code dog}. */
public enum Animal {
    CAT("cat"),
    DOG("dog");

    private final String column;

    Animal(String column) {
        this.column = column;
    }

    public String column() {
        return column;
    }

    public static Animal ofColumn(String column) {
        for (Animal animal : values()) {
            if (animal.column.equals(column)) {
                return animal;
            }
        }
        throw new IllegalStateException("Unknown companion in the database: " + column);
    }

    /** The animal a caller means by {@code cat}, {@code dog} or the Portuguese {@code gato}, {@code cachorro}. */
    public static Optional<Animal> parse(String text) {
        String wanted = Normalizer.normalize(text.strip(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
        return switch (wanted) {
            case "cat", "gato" -> Optional.of(CAT);
            case "dog", "cachorro", "cao" -> Optional.of(DOG);
            default -> Optional.empty();
        };
    }
}
