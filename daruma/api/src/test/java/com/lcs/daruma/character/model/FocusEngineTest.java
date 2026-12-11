package com.lcs.daruma.character.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class FocusEngineTest {

    private static final Rules RULES = Rules.CURRENT;
    private static final LocalDate FIRST_MONDAY = LocalDate.parse("2026-09-07");

    /** One session a day from the first Monday for ten weeks, up to {@code today}: 7 points a week, 70 at the end. */
    private static MaturityEngine trainingEveryDay(String today) {
        LocalDate now = LocalDate.parse(today);
        List<WorkoutInput> sessions = new ArrayList<>();
        for (int i = 0; i < 70; i++) {
            LocalDate day = FIRST_MONDAY.plusDays(i);
            if (!day.isAfter(now)) {
                sessions.add(new WorkoutInput("w-" + day, day, "Bulk", 60, 6, List.of(), day.atTime(20, 0)));
            }
        }
        WeekEngine weeks = new WeekEngine(
                now,
                FIRST_MONDAY,
                Map.of(),
                sessions,
                List.of(),
                List.of(),
                new SettingsHistory(List.of(), RULES),
                RULES);
        return new MaturityEngine(now, Map.of(), sessions, List.of(), weeks, RULES);
    }

    private static FocusInput add(Habit habit, LocalDate day) {
        return new FocusInput(
                habit, true, LocalDateTime.of(day, java.time.LocalTime.NOON).toInstant(ZoneOffset.UTC), day);
    }

    @Test
    void aFocusThatReachesConsolidadoLeavesTheFoci() {
        List<FocusInput> chosen = List.of(add(Habit.TRAINING, FIRST_MONDAY));

        // Week 10 is open with 65 points: still short of 66.
        assertThat(FocusEngine.foci(chosen, trainingEveryDay("2026-11-10"))).containsExactly(Habit.TRAINING);
        // Week 10 closed with 70: the focus is Consolidado and leaves.
        assertThat(FocusEngine.foci(chosen, trainingEveryDay("2026-11-16"))).isEmpty();
        // Two idle weeks bring the score to 62, below Consolidado again, and the focus stays out.
        MaturityEngine fallen = trainingEveryDay("2026-12-01");
        assertThat(fallen.maturity(Habit.TRAINING).score()).isEqualTo(62);
        assertThat(FocusEngine.foci(chosen, fallen)).isEmpty();
    }
}
