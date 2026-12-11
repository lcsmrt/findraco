package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * An effective workout session; its load is effort x minutes (sRPE). {@code firstRecorded} is the local time the
 * session key was first recorded.
 */
public record WorkoutInput(
        String key,
        LocalDate day,
        String gym,
        int minutes,
        int effort,
        List<SetInput> sets,
        LocalDateTime firstRecorded) {

    public int load() {
        return effort * minutes;
    }
}
