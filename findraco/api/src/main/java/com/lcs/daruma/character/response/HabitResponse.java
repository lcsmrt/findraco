package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.model.HabitWeek;
import com.lcs.daruma.character.model.WeekEngine;
import java.util.Locale;
import org.jspecify.annotations.Nullable;

/**
 * A habit in a week ({@code name} is the label as a screen writes it): what counted against the target in force, whether the week is good, the folgas held now (only in the current week; absent for any other, whose balance is no longer its own), the
 * ones used in that week and the one a good week earned.
 */
public record HabitResponse(
        String habit,
        String label,
        String name,
        int done,
        int target,
        boolean good,
        @Nullable Integer folgas,
        int folgaUsed,
        int folgaEarned) {

    public static HabitResponse of(WeekEngine weeks, Habit habit, HabitWeek week, boolean current) {
        return new HabitResponse(
                habit.name().toLowerCase(Locale.ROOT),
                habit.label(),
                habit.displayName(),
                week.count(),
                week.target(),
                week.good(),
                current ? weeks.balance(habit) : null,
                week.fundedFolgaDays().size(),
                week.folgaEarned());
    }
}
