package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.util.List;

/** An effective workout session; its load is effort x minutes (sRPE). */
public record WorkoutInput(String key, LocalDate day, String gym, int minutes, int effort, List<SetInput> sets) {

    public int load() {
        return effort * minutes;
    }
}
