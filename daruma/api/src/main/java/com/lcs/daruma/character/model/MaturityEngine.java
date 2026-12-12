package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Derives each habit's maturity from the facts: every repetition recorded on time adds a point, and each closed week
 * takes away the reference opportunities that were neither done on time nor covered by a funded folga. The score never
 * goes below zero; the open week only adds.
 */
public final class MaturityEngine {

    private final Rules.Maturity rules;
    private final Rules gameRules;
    private final Map<Habit, HabitMaturity> maturity = new EnumMap<>(Habit.class);
    private final Map<Habit, Map<LocalDate, Integer>> peakInWeek = new EnumMap<>(Habit.class);

    public MaturityEngine(
            LocalDate today,
            Map<LocalDate, NightScore> nights,
            Collection<WorkoutInput> sessions,
            Collection<ReadingInput> readings,
            WeekEngine weeks,
            Rules rules) {
        this.rules = rules.maturity();
        this.gameRules = rules;
        Map<Habit, Map<LocalDate, Integer>> repetitions = new EnumMap<>(Habit.class);
        Map<Habit, LocalDate> firstDay = new EnumMap<>(Habit.class);
        List<LocalDate> sleepDays = new ArrayList<>();
        Set<LocalDate> sleepOnTime = new HashSet<>();
        nights.forEach((date, night) -> {
            sleepDays.add(date);
            if (night.good() && onTime(date, night.night().firstRecorded())) {
                sleepOnTime.add(date);
            }
        });
        Set<LocalDate> trainingOnTime = new HashSet<>();
        sessions.forEach(session -> {
            if (onTime(session.day(), session.firstRecorded())) {
                trainingOnTime.add(session.day());
            }
        });
        Map<LocalDate, Integer> pagesOnTime = new HashMap<>();
        readings.forEach(reading -> {
            if (onTime(reading.day(), reading.firstRecorded())) {
                pagesOnTime.merge(reading.day(), reading.pages(), Integer::sum);
            }
        });
        Set<LocalDate> readingOnTime = new HashSet<>();
        pagesOnTime.forEach((day, pages) -> {
            if (pages >= 1) {
                readingOnTime.add(day);
            }
        });
        repetitions.put(Habit.SLEEP, perWeek(sleepOnTime));
        repetitions.put(Habit.TRAINING, perWeek(trainingOnTime));
        repetitions.put(Habit.READING, perWeek(readingOnTime));
        sessions.stream()
                .map(WorkoutInput::day)
                .min(LocalDate::compareTo)
                .ifPresent(d -> firstDay.put(Habit.TRAINING, d));
        readings.stream()
                .map(ReadingInput::day)
                .min(LocalDate::compareTo)
                .ifPresent(d -> firstDay.put(Habit.READING, d));
        sleepDays.stream().min(LocalDate::compareTo).ifPresent(d -> firstDay.put(Habit.SLEEP, d));

        LocalDate currentWeek = WeekEngine.weekStartOf(today, gameRules);
        for (Habit habit : Habit.values()) {
            Map<LocalDate, Integer> after = new TreeMap<>();
            peakInWeek.put(habit, after);
            int score = 0;
            LocalDate first = firstDay.get(habit);
            if (first != null) {
                for (LocalDate weekStart = WeekEngine.weekStartOf(first, gameRules);
                        !weekStart.isAfter(currentWeek);
                        weekStart = weekStart.plusWeeks(1)) {
                    int reps = repetitions.get(habit).getOrDefault(weekStart, 0);
                    boolean closed = today.isAfter(weekStart.plusDays(6));
                    after.put(weekStart, score + reps);
                    if (closed) {
                        int funded =
                                weeks.week(habit, weekStart).fundedFolgaDays().size();
                        int missed = Math.max(0, this.rules.referencePerWeek().get(habit) - reps - funded);
                        score = Math.max(0, score + reps - missed);
                    } else {
                        score += reps;
                    }
                }
            }
            maturity.put(habit, HabitMaturity.of(habit, score, this.rules.stageStarts()));
        }
    }

    /** Whether a fact of {@code day} first recorded at {@code firstRecorded} (local) still earns its point. */
    private boolean onTime(LocalDate day, java.time.LocalDateTime firstRecorded) {
        return firstRecorded.isBefore(day.plusDays(1L + rules.onTimeDaysAfter()).atTime(rules.dayRollover()));
    }

    private Map<LocalDate, Integer> perWeek(Set<LocalDate> days) {
        Map<LocalDate, Integer> byWeek = new HashMap<>();
        days.forEach(day -> byWeek.merge(WeekEngine.weekStartOf(day, gameRules), 1, Integer::sum));
        return byWeek;
    }

    public HabitMaturity maturity(Habit habit) {
        return maturity.get(habit);
    }

    /** Every habit's maturity in {@link Habit} order. */
    public List<HabitMaturity> all() {
        return java.util.Arrays.stream(Habit.values()).map(maturity::get).toList();
    }

    /**
     * Whether the habit reached Consolidado at any moment of a week whose first day is on or after the first day of the week of
     * {@code day}: the peak of a closed week is its score before the missed reps are subtracted.
     */
    public boolean reachedConsolidadoSince(Habit habit, LocalDate day) {
        int consolidado = MaturityStage.CONSOLIDADO.start(rules.stageStarts());
        LocalDate from = WeekEngine.weekStartOf(day, gameRules);
        return peakInWeek.get(habit).entrySet().stream()
                .anyMatch(e -> !e.getKey().isBefore(from) && e.getValue() >= consolidado);
    }
}
