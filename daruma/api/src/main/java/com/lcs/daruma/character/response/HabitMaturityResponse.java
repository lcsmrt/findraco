package com.lcs.daruma.character.response;

import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.model.HabitMaturity;
import java.util.List;
import java.util.Locale;
import org.jspecify.annotations.Nullable;

/**
 * A habit's maturity: its score, the stage it is in and what is left to the next one (absent at Consolidado), and
 * whether it is in focus. {@code stage} and {@code nextStage} are the names a screen shows.
 */
public record HabitMaturityResponse(
        String habit,
        String name,
        String stage,
        int score,
        @Nullable Integer pointsToNext,
        @Nullable String nextStage,
        boolean focus) {

    /** The habits in focus first, in focus order, then the others in {@link Habit} order. */
    public static List<HabitMaturityResponse> of(List<HabitMaturity> maturity, List<Habit> foci) {
        return java.util.stream.Stream.concat(
                        foci.stream(), java.util.Arrays.stream(Habit.values()).filter(habit -> !foci.contains(habit)))
                .map(habit -> maturity.stream()
                        .filter(m -> m.habit() == habit)
                        .findFirst()
                        .orElseThrow())
                .map(m -> new HabitMaturityResponse(
                        m.habit().name().toLowerCase(Locale.ROOT),
                        m.habit().displayName(),
                        m.stage().label(),
                        m.score(),
                        m.pointsToNext(),
                        m.next() == null ? null : m.next().label(),
                        foci.contains(m.habit())))
                .toList();
    }
}
