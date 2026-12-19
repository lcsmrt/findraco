package com.lcs.daruma.character.model;

/**
 * The estimated one-rep max of a set and its error band. The estimate is Epley's; the band comes from how much the reps
 * a person does at a given share of the one-rep max vary between people, fitted to Nuzzo et al. 2023 (a spread of 2.51
 * reps at 80% and 4.36 at 60%), so it widens with the reps. One rep is the load itself, with no band.
 */
public final class Strength {

    private Strength() {}

    /** Epley: the load for one rep, else load x (1 + reps / 30). */
    public static double estimate(double totalKg, double reps) {
        return reps <= 1 ? totalKg : totalKg * (1 + reps / 30.0);
    }

    /** The between-person spread of reps around {@code reps}. */
    static double repsSpread(int reps) {
        return Math.exp(3.129 - 2.761 / (1 + reps / 30.0));
    }

    /** The lowest estimate of the band: the set estimated at fewer reps by the spread, never under the load. */
    public static double low(double totalKg, int reps) {
        if (reps <= 1) {
            return totalKg;
        }
        return Math.max(totalKg, estimate(totalKg, Math.max(1, reps - repsSpread(reps))));
    }

    /** The highest estimate of the band: the set estimated at more reps by the spread. */
    public static double high(double totalKg, int reps) {
        if (reps <= 1) {
            return totalKg;
        }
        return estimate(totalKg, reps + repsSpread(reps));
    }
}
