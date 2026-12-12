package com.lcs.daruma.character.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import org.junit.jupiter.api.Test;

class SuggestionsTest {

    private static final Rules RULES = Rules.CURRENT;
    private static final LocalDate MONDAY = LocalDate.parse("2026-12-07");

    private static List<String> trainingSuggestions(
            LocalDate today, int target, Map<LocalDate, List<String>> plans, List<LocalDate> sessions) {
        Status status = StatusEngine.compute(today, Map.of(), List.of(), List.of(), RULES);
        HabitWeek training =
                new HabitWeek(Habit.TRAINING, MONDAY, sessions.size(), target, false, false, List.of(), List.of(), 0);
        HabitWeek reading = new HabitWeek(Habit.READING, MONDAY, 5, 5, true, false, List.of(), List.of(), 0);
        return Suggestions.of(today, status, List.of(), training, reading, sessions, plans, OptionalDouble.empty());
    }

    @Test
    void trainingLineListsPlannedThenFreeShortDays() {
        Map<LocalDate, List<String>> everyPlannedDay = Map.of(
                MONDAY,
                List.of("A"),
                MONDAY.plusDays(2),
                List.of("B"),
                MONDAY.plusDays(4),
                List.of("A"),
                MONDAY.plusDays(5),
                List.of("B"));
        Map<LocalDate, List<String>> fiveDays = Map.of(
                MONDAY,
                List.of("A"),
                MONDAY.plusDays(2),
                List.of("B"),
                MONDAY.plusDays(4),
                List.of("A"),
                MONDAY.plusDays(5),
                List.of("B"),
                MONDAY.plusDays(6),
                List.of("A"));

        // Planned days cover what is missing: no free days named.
        assertThat(trainingSuggestions(MONDAY, 4, everyPlannedDay, List.of()))
                .containsExactly("Faltam 4 treinos para a meta: planejados seg, qua, sex, sáb.");
        // Fewer planned days than missing: the free days follow.
        assertThat(trainingSuggestions(MONDAY, 6, fiveDays, List.of()))
                .containsExactly(
                        "Faltam 6 treinos para a meta: planejados seg, qua, sex, sáb, dom; dias livres ter, qui.");
        // Nothing planned: only free days, and a day with a session is neither.
        assertThat(trainingSuggestions(MONDAY.plusDays(5), 2, Map.of(), List.of()))
                .containsExactly("Faltam 2 treinos para a meta; dias livres sáb, dom.");
        assertThat(trainingSuggestions(MONDAY.plusDays(5), 2, Map.of(), List.of(MONDAY.plusDays(5))))
                .containsExactly("Falta 1 treino para a meta; dias livres dom.");
    }

    @Test
    void dorSuggestionNamesTheEndRelativeToToday() {
        Status status = StatusEngine.compute(MONDAY, Map.of(), List.of(), List.of(), RULES);
        HabitWeek training = new HabitWeek(Habit.TRAINING, MONDAY, 3, 3, true, false, List.of(), List.of(), 0);
        HabitWeek reading = new HabitWeek(Habit.READING, MONDAY, 5, 5, true, false, List.of(), List.of(), 0);
        Condition dor = new Condition(
                ConditionCode.DOR_MUSCULAR,
                "Dor muscular",
                com.lcs.daruma.training.model.MuscleGroup.PEITO,
                ConditionKind.DEBUFF,
                "origem",
                "efeito",
                MONDAY.plusDays(1),
                "saída");

        assertThat(Suggestions.of(
                        MONDAY, status, List.of(dor), training, reading, List.of(), Map.of(), OptionalDouble.empty()))
                .containsExactly("Evite treinar peito até amanhã.");
    }
}
