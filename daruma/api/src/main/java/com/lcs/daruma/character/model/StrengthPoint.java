package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.util.OptionalDouble;

/**
 * A session day of one line: its best estimate with the band, the line there (the best estimate of that day and the 59
 * before it) and the set it came from as told ({@code kg}: the added load for a bodyweight exercise, whose estimate
 * adds {@code bodyweightKg}, the bodyweight in force that day).
 */
public record StrengthPoint(
        LocalDate day,
        double estimateKg,
        double lowKg,
        double highKg,
        double lineKg,
        double kg,
        int reps,
        OptionalDouble bodyweightKg) {

    /** Half the band over the estimate: 0.072 for a set of 10 reps. */
    public double margin() {
        return (highKg - lowKg) / 2 / estimateKg;
    }
}
