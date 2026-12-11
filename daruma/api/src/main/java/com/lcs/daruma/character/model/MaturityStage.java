package com.lcs.daruma.character.model;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** How established a habit is, from its maturity score. */
public enum MaturityStage {
    NOVO("Novo"),
    EM_FORMACAO("Em formação"),
    ESTAVEL("Estável"),
    CONSOLIDADO("Consolidado");

    private final String label;

    MaturityStage(String label) {
        this.label = label;
    }

    /** The name as a screen shows it: "Em formação". */
    public String label() {
        return label;
    }

    /** Where this stage starts among {@code starts}, which lists one start per stage in order. */
    public int start(List<Integer> starts) {
        return starts.get(List.of(values()).indexOf(this));
    }

    /** The stage after this one, or null at the last. */
    public @Nullable MaturityStage next() {
        int index = List.of(values()).indexOf(this) + 1;
        return index < values().length ? values()[index] : null;
    }

    /** Whether this stage is {@code other} or a later one. */
    public boolean atLeast(MaturityStage other) {
        return compareTo(other) >= 0;
    }

    /** The stage whose start is the last one at or below {@code score}; {@code starts} lists one start per stage. */
    public static MaturityStage of(int score, List<Integer> starts) {
        MaturityStage found = NOVO;
        for (MaturityStage stage : values()) {
            if (score >= stage.start(starts)) {
                found = stage;
            }
        }
        return found;
    }
}
