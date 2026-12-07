package com.lcs.daruma.character.model;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;

/** The facts a player can remove: the column kind a removal is stored with and the word Claude uses for it. */
public enum RemovalKind {
    NIGHT("night", "noite"),
    CHECKIN("checkin", "checkin"),
    WORKOUT("workout", "treino"),
    READING("reading", "leitura"),
    WEIGHT("weight", "peso"),
    VO2MAX("vo2max", "vo2max");

    private final String column;
    private final String word;

    RemovalKind(String column, String word) {
        this.column = column;
        this.word = word;
    }

    public String column() {
        return column;
    }

    public String word() {
        return word;
    }

    /** The kind a caller means by its Portuguese word or its column, ignoring case and accents. */
    public static Optional<RemovalKind> parse(String text) {
        String wanted = Normalizer.normalize(text.strip(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
        for (RemovalKind kind : values()) {
            if (kind.word.equals(wanted) || kind.column.equals(wanted)) {
                return Optional.of(kind);
            }
        }
        return Optional.empty();
    }
}
