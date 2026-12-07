package com.lcs.daruma.reading.model;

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
}
