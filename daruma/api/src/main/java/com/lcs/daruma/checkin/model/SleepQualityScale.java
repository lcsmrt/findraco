package com.lcs.daruma.checkin.model;

/**
 * The check-in's sleep quality in its two directions. Told (API, tool, screen): 1 = péssima to 7 = muito bem, the
 * direction of the word. Stored ({@code checkin_facts.sleep_quality}): the Hooper scale, 1 = muito bem to 7 = péssima,
 * which every rule reads. The conversion {@code 8 - x} is its own inverse and happens only at the boundary.
 */
public final class SleepQualityScale {

    private static final int FLIP = 8;

    private SleepQualityScale() {}

    /** The Hooper value to store for a rating told from 1 (péssima) to 7 (muito bem). */
    public static int toStored(int told) {
        return FLIP - told;
    }

    /** The rating to tell back for a stored Hooper value. */
    public static int toTold(int stored) {
        return FLIP - stored;
    }
}
