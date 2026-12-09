package com.lcs.daruma.training.model;

/** What an exercise is done with; only free-barbell lifts can be a ruler for Força. */
public enum Equipment {
    BARRA_LIVRE("Barra livre"),
    HALTER("Halter"),
    MAQUINA("Máquina"),
    CABO("Cabo"),
    PESO_CORPORAL("Peso corporal");

    private final String label;

    Equipment(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Machines and cables differ from gym to gym, so a load on one does not read on another (equivalences). */
    public boolean convertible() {
        return this == MAQUINA || this == CABO;
    }
}
