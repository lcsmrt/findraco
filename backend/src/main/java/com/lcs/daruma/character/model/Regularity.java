package com.lcs.daruma.character.model;

import java.util.OptionalDouble;

/** Same-state minutes over compared minutes of the pairs in a 7-night window; the SRI is derived from them. */
public record Regularity(int pairs, long sameMinutes, long comparedMinutes) {

    /** SRI = -100 + 200 * the fraction of minutes in the same state 24 h apart. */
    public double sri() {
        return -100.0 + 200.0 * sameMinutes / comparedMinutes;
    }

    /** The point is given at {@code threshold} or more, compared in integers so 86.0 is not lost to rounding. */
    public boolean reaches(int threshold) {
        return 200 * sameMinutes >= (100L + threshold) * comparedMinutes;
    }

    public OptionalDouble sriValue() {
        return OptionalDouble.of(sri());
    }
}
