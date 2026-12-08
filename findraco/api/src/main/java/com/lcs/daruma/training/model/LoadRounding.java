package com.lcs.daruma.training.model;

/** A converted load made a load one can set: down to a multiple of 2.5 kg, never below 0 (TRR-04 AC5). */
public final class LoadRounding {

    private static final double STEP = 2.5;
    private static final double EPSILON = 1e-9;

    private LoadRounding() {}

    public static double down(double kg) {
        return Math.max(0, Math.floor(kg / STEP + EPSILON) * STEP);
    }
}
