package com.lcs.daruma.reading.model;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;

/** The areas of knowledge a book belongs to; Sabedoria shows pages per area. */
public enum KnowledgeArea {
    FILOSOFIA("Filosofia"),
    HISTORIA("História"),
    CIENCIA("Ciência"),
    TECNOLOGIA("Tecnologia"),
    PSICOLOGIA("Psicologia"),
    ECONOMIA_NEGOCIOS("Economia e negócios"),
    SAUDE("Saúde"),
    ARTE("Arte"),
    LITERATURA("Literatura"),
    ESPIRITUALIDADE("Espiritualidade"),
    POLITICA_SOCIEDADE("Política e sociedade"),
    OUTRA("Outra");

    private final String label;

    KnowledgeArea(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** The area a caller means by its code or its Portuguese name, ignoring case and accents. */
    public static Optional<KnowledgeArea> parse(String text) {
        String wanted = normalize(text);
        for (KnowledgeArea area : values()) {
            if (normalize(area.name()).equals(wanted) || normalize(area.label).equals(wanted)) {
                return Optional.of(area);
            }
        }
        return Optional.empty();
    }

    private static String normalize(String text) {
        return Normalizer.normalize(text.strip(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[ _-]+", "_")
                .toLowerCase(Locale.ROOT);
    }
}
