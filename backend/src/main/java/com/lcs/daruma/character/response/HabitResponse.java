package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.model.HabitWeek;
import com.lcs.daruma.character.model.WeekEngine;
import java.util.Locale;

/**
 * A habit in a week: what counted against the target in force, whether the week is good, the folgas held now, the
 * ones used in that week and the one a good week earned.
 */
public record HabitResponse(
        String habit, String label, int done, int target, boolean good, int folgas, int folgaUsed, int folgaEarned) {

    public static HabitResponse of(WeekEngine weeks, Habit habit, HabitWeek week) {
        return new HabitResponse(
                habit.name().toLowerCase(Locale.ROOT),
                habit.label(),
                week.count(),
                week.target(),
                week.good(),
                weeks.balance(habit),
                week.fundedFolgaDays().size(),
                week.folgaEarned());
    }
}
