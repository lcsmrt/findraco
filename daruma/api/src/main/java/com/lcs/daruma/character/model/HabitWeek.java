package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.util.List;

/**
 * A habit's week: what counted (folgas that the balance funds included), the target in force on its first day, and the
 * folgas used and unfunded. A good week that closed without any folga earns one.
 */
public record HabitWeek(
        Habit habit,
        LocalDate weekStart,
        int count,
        int target,
        boolean good,
        boolean closed,
        List<LocalDate> fundedFolgaDays,
        List<LocalDate> unfundedFolgaDays,
        int folgaEarned) {}
