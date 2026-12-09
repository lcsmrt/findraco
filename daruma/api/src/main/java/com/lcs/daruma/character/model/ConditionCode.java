package com.lcs.daruma.character.model;

/** The conditions of the character, in the name they carry on screen. */
public enum ConditionCode {
    DOR_MUSCULAR("Dor muscular"),
    PRIVADO_DE_SONO("Privado de sono"),
    SOBRECARREGADO("Sobrecarregado"),
    DESCANSADO("Descansado");

    private final String label;

    ConditionCode(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
