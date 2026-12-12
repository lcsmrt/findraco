package com.lcs.daruma.character.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * The targets over time. Changing a target never rewrites a past week: a day is judged by the row in force on it, the
 * newest recorded among those effective by then, or the defaults when none is.
 */
public record SettingsHistory(List<SettingsInput> rows, Rules rules) {

    public SettingsInput inForce(LocalDate day) {
        return rows.stream()
                .filter(row -> !row.effectiveFrom().isAfter(day))
                .max(Comparator.comparing(SettingsInput::effectiveFrom).thenComparing(SettingsInput::recordedAt))
                .orElseGet(() -> new SettingsInput(
                        LocalDate.MIN,
                        Instant.EPOCH,
                        rules.weeks().defaultTraining(),
                        rules.weeks().defaultReading(),
                        Map.of()));
    }

    /** The wake time set for {@code day}'s weekday by the row in force that day; none when the weekday has none. */
    public @Nullable LocalTime wakeTarget(LocalDate day) {
        return inForce(day).wake().get(day.getDayOfWeek());
    }

    public int target(Habit habit, LocalDate weekStart) {
        return switch (habit) {
            case SLEEP -> rules.weeks().sleepGoodNights();
            case TRAINING -> inForce(weekStart).trainingPerWeek();
            case READING -> inForce(weekStart).readingDaysPerWeek();
        };
    }
}
