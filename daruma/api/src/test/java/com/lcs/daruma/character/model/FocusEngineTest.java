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
    private static final LocalDate FIRST_SUNDAY = LocalDate.parse("2026-09-06");

    /** One session a day from the first Sunday for ten weeks, up to {@code today}: 7 points a week, 70 at the end. */
    private static MaturityEngine trainingEveryDay(String today) {
        LocalDate now = LocalDate.parse(today);
        List<WorkoutInput> sessions = new ArrayList<>();
        for (int i = 0; i < 70; i++) {
            LocalDate day = FIRST_SUNDAY.plusDays(i);
            if (!day.isAfter(now)) {
                sessions.add(new WorkoutInput("w-" + day, day, "Bulk", 60, 6, List.of(), day.atTime(20, 0)));
            }
        }
        WeekEngine weeks = new WeekEngine(
                now,
                FIRST_SUNDAY,
                Map.of(),
                sessions,
                List.of(),
                List.of(),
                new SettingsHistory(List.of(), RULES),
                RULES);
        return new MaturityEngine(now, Map.of(), sessions, List.of(), weeks, RULES);
    }

    /** Nine full weeks of 7 points (63), then {@code inWeekTen} sessions from the first day of week 10, up to {@code today}. */
    private static MaturityEngine trainingAtSixtyThree(String today, int inWeekTen) {
        LocalDate now = LocalDate.parse(today);
        List<WorkoutInput> sessions = new ArrayList<>();
        for (int i = 0; i < 63 + inWeekTen; i++) {
            LocalDate day = FIRST_SUNDAY.plusDays(i);
            sessions.add(new WorkoutInput("w-" + day, day, "Bulk", 60, 6, List.of(), day.atTime(20, 0)));
        }
        WeekEngine weeks = new WeekEngine(
                now,
                FIRST_SUNDAY,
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
        List<FocusInput> chosen = List.of(add(Habit.TRAINING, FIRST_SUNDAY));

        // Week 10 is open with 65 points: still short of 66.
        assertThat(FocusEngine.foci(chosen, trainingEveryDay("2026-11-09"))).containsExactly(Habit.TRAINING);
        // Week 10 closed with 70: the focus is Consolidado and leaves.
        assertThat(FocusEngine.foci(chosen, trainingEveryDay("2026-11-16"))).isEmpty();
        // Two idle weeks bring the score to 62, below Consolidado again, and the focus stays out.
        MaturityEngine fallen = trainingEveryDay("2026-12-01");
        assertThat(fallen.maturity(Habit.TRAINING).score()).isEqualTo(62);
        assertThat(FocusEngine.foci(chosen, fallen)).isEmpty();

        // A peak inside a week that closes lower: Treino at 63 reaches 66 midweek.
        List<FocusInput> peaked = List.of(add(Habit.TRAINING, FIRST_SUNDAY.plusWeeks(9)));
        // Treino at 63 with three on-time sessions in week 10: 66 midweek, the focus leaves.
        MaturityEngine midweek = trainingAtSixtyThree("2026-11-11", 3);
        assertThat(midweek.maturity(Habit.TRAINING).score()).isEqualTo(66);
        assertThat(FocusEngine.foci(peaked, midweek)).isEmpty();
        // The week closes at 65, and the focus does not come back.
        MaturityEngine closed = trainingAtSixtyThree("2026-11-16", 3);
        assertThat(closed.maturity(Habit.TRAINING).score()).isEqualTo(65);
        assertThat(FocusEngine.foci(peaked, closed)).isEmpty();
    }

    @Test
    void aHabitThatLeftAtConsolidadoCanBeChosenAgain() {
        MaturityEngine fallen = trainingEveryDay("2026-12-01");
        List<FocusInput> chosen =
                List.of(add(Habit.TRAINING, FIRST_SUNDAY), add(Habit.TRAINING, LocalDate.parse("2026-12-01")));
        assertThat(FocusEngine.foci(List.of(chosen.get(0)), fallen)).isEmpty();
        assertThat(FocusEngine.foci(chosen, fallen)).containsExactly(Habit.TRAINING);
    }
}
