package com.lcs.daruma.character.model;

/** Durations written the way they are read: "45 min", "1 h 35", "2 h 24", "3 h". */
public final class Durations {

    private static final int MINUTES_PER_HOUR = 60;

    private Durations() {}

    public static String hoursAndMinutes(double hours) {
        return minutes(Math.round(hours * MINUTES_PER_HOUR));
    }

    public static String minutes(long minutes) {
        long wholeHours = minutes / MINUTES_PER_HOUR;
        long rest = minutes % MINUTES_PER_HOUR;
        if (wholeHours == 0) {
            return rest + " min";
        }
        return rest == 0 ? wholeHours + " h" : wholeHours + " h " + rest;
    }
}
