package com.lcs.daruma.character.model;

/** Where a value sits on a ruler: the tier reached, the next one (none at the top) and the way to it in percent. */
public record Tier(int index, String name, String nextName, double progressPercent) {

    /** The continuous position on the ruler: the tier index plus the fraction toward the next tier. */
    public double position() {
        return index + progressPercent / 100.0;
    }
}
