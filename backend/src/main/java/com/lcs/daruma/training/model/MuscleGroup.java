package com.lcs.daruma.training.model;

/** The muscle groups of the catalog; a group counts the sets of the exercises whose primary group it is. */
public enum MuscleGroup {
    PEITO("Peito"),
    COSTAS("Costas"),
    OMBROS("Ombros"),
    BICEPS("Bíceps"),
    TRICEPS("Tríceps"),
    QUADRICEPS("Quadríceps"),
    POSTERIORES("Posteriores"),
    GLUTEOS("Glúteos"),
    PANTURRILHAS("Panturrilhas"),
    ABDOMEN("Abdômen");

    private final String label;

    MuscleGroup(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
