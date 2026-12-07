package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.util.Map;

/** Fadiga day by day: the value a day starts with (after its check-in) and the value it ends with (after its load). */
public record FadigaSeries(Map<LocalDate, Double> before, Map<LocalDate, Double> after) {

    public double beforeOn(LocalDate day) {
        return before.getOrDefault(day, 0.0);
    }

    public double on(LocalDate day) {
        return after.getOrDefault(day, 0.0);
    }

    public boolean has(LocalDate day) {
        return after.containsKey(day);
    }
}
