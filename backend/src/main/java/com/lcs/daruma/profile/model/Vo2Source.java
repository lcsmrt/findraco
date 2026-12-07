package com.lcs.daruma.profile.model;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;

/** Where a VO2max came from: a lab test, a watch estimate or the Cooper 12-minute run. */
public enum Vo2Source {
    LAB("lab"),
    WATCH("watch"),
    COOPER("cooper");

    private final String column;

    Vo2Source(String column) {
        this.column = column;
    }

    public String column() {
        return column;
    }

    /** The source a caller names: the stored word or its Portuguese one (laboratorio, relogio). */
    public static Optional<Vo2Source> parse(String text) {
        String wanted = Normalizer.normalize(text.strip(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
        return switch (wanted) {
            case "lab", "laboratorio" -> Optional.of(LAB);
            case "watch", "relogio" -> Optional.of(WATCH);
            case "cooper" -> Optional.of(COOPER);
            default -> Optional.empty();
        };
    }
}
