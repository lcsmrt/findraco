package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Judges each habit's weeks against their targets, earns and spends folgas, tracks streaks and moves Saúde. A week runs
 * from the rules' week start (Sunday) to the day before it comes round again and closes when its last game day ends; a night belongs to the week of the date it starts.
 *
 * <p>Folgas follow the facts: the balance is recomputed from the weeks, a use counts only while the balance at that
 * point funds it, and an unfunded use is reported instead of counted (a retroactive record can lower a balance).
 */
public final class WeekEngine {

    private final LocalDate today;
    private final SettingsHistory settings;
    private final Rules rules;
    private final Map<LocalDate, NightScore> nights;
    private final List<WorkoutInput> sessions;
    private final Map<Habit, Map<LocalDate, HabitWeek>> weeks = new EnumMap<>(Habit.class);
    private final Map<Habit, Integer> balance = new EnumMap<>(Habit.class);
    private final Map<Habit, Integer> streak = new EnumMap<>(Habit.class);
    private final List<Milestone> milestones = new ArrayList<>();
    private final Map<Habit, Set<LocalDate>> countingDays = new EnumMap<>(Habit.class);
    private final Map<LocalDate, Integer> readingPages = new HashMap<>();
    private final Map<Habit, Map<LocalDate, Integer>> baseCounts = new EnumMap<>(Habit.class);
    private final Map<LocalDate, Integer> recordedNights = new HashMap<>();
    private final Map<LocalDate, Double> saudeChange = new HashMap<>();
    private final Map<LocalDate, Double> saudeAfterWeek = new HashMap<>();
    private double saude;

    public WeekEngine(
            LocalDate today,
            LocalDate firstRecordDay,
            Map<LocalDate, NightScore> nights,
            Collection<WorkoutInput> sessions,
            Collection<ReadingInput> readings,
            Collection<FolgaInput> folgas,
            SettingsHistory settings,
            Rules rules) {
        this.today = today;
        this.settings = settings;
        this.rules = rules;
        this.nights = nights;
        this.sessions = List.copyOf(sessions);
        readings.forEach(reading -> readingPages.merge(reading.day(), reading.pages(), Integer::sum));
        countingDays.put(Habit.SLEEP, goodNightDays());
        countingDays.put(Habit.TRAINING, trainingDays());
        countingDays.put(Habit.READING, readingDays());
        countByWeek();
        Map<Habit, TreeSet<LocalDate>> usesByHabit = new EnumMap<>(Habit.class);
        folgas.forEach(f ->
                usesByHabit.computeIfAbsent(f.habit(), h -> new TreeSet<>()).add(f.day()));
        LocalDate currentWeek = weekStartOf(today, rules);
        LocalDate firstWeek = firstRecordDay == null || firstRecordDay.isAfter(today)
                ? currentWeek
                : weekStartOf(firstRecordDay, rules);
        for (Habit habit : Habit.values()) {
            judge(habit, firstWeek, currentWeek, usesByHabit.getOrDefault(habit, new TreeSet<>()));
        }
        this.saude = computeSaude(firstWeek, currentWeek);
    }

    /** The first day of the week {@code day} belongs to; it identifies the week. */
    public static LocalDate weekStartOf(LocalDate day, Rules rules) {
        return day.with(
                java.time.temporal.TemporalAdjusters.previousOrSame(rules.week().start()));
    }

    private Set<LocalDate> goodNightDays() {
        Set<LocalDate> days = new HashSet<>();
        nights.forEach((date, night) -> {
            if (night.good()) {
                days.add(date);
            }
        });
        return days;
    }

    private Set<LocalDate> trainingDays() {
        Set<LocalDate> days = new HashSet<>();
        sessions.forEach(session -> days.add(session.day()));
        return days;
    }

    private Set<LocalDate> readingDays() {
        Set<LocalDate> days = new HashSet<>();
        readingPages.forEach((day, pages) -> {
            if (pages >= 1) {
                days.add(day);
            }
        });
        return days;
    }

    private void judge(Habit habit, LocalDate firstWeek, LocalDate currentWeek, NavigableSet<LocalDate> uses) {
        Map<LocalDate, HabitWeek> byWeek = new TreeMap<>();
        weeks.put(habit, byWeek);
        int held = 0;
        int run = 0;
        for (LocalDate weekStart = firstWeek; !weekStart.isAfter(currentWeek); weekStart = weekStart.plusWeeks(1)) {
            int count = baseCount(habit, weekStart);
            List<LocalDate> funded = new ArrayList<>();
            List<LocalDate> unfunded = new ArrayList<>();
            for (LocalDate day : uses.subSet(weekStart, true, weekStart.plusDays(6), true)) {
                if (countingDays.get(habit).contains(day)) {
                    continue;
                }
                if (held > 0) {
                    held--;
                    count++;
                    funded.add(day);
                } else {
                    unfunded.add(day);
                }
            }
            int target = settings.target(habit, weekStart);
            boolean good = count >= target;
            boolean closed = today.isAfter(weekStart.plusDays(6));
            int earned = 0;
            if (closed) {
                if (good && funded.isEmpty()) {
                    earned = 1;
                    held = Math.min(rules.weeks().folgaCap(), held + 1);
                }
                run = good ? run + 1 : 0;
                if (good && rules.weeks().milestones().contains(run)) {
                    milestones.add(new Milestone(habit, run, weekStart));
                }
            }
            byWeek.put(
                    weekStart, new HabitWeek(habit, weekStart, count, target, good, closed, funded, unfunded, earned));
        }
        balance.put(habit, held);
        streak.put(habit, run);
    }

    /** Counts each habit's days (sessions for Treino) and the recorded nights per week once, so a week is a lookup. */
    private void countByWeek() {
        Map<LocalDate, Integer> sleep = new HashMap<>();
        countingDays.get(Habit.SLEEP).forEach(day -> sleep.merge(weekStartOf(day, rules), 1, Integer::sum));
        Map<LocalDate, Integer> training = new HashMap<>();
        sessions.forEach(session -> training.merge(weekStartOf(session.day(), rules), 1, Integer::sum));
        Map<LocalDate, Integer> reading = new HashMap<>();
        countingDays.get(Habit.READING).forEach(day -> reading.merge(weekStartOf(day, rules), 1, Integer::sum));
        baseCounts.put(Habit.SLEEP, sleep);
        baseCounts.put(Habit.TRAINING, training);
        baseCounts.put(Habit.READING, reading);
        nights.keySet().forEach(day -> recordedNights.merge(weekStartOf(day, rules), 1, Integer::sum));
    }

    /** What counts in a week before folgas: good nights, sessions, or days with at least one page. */
    private int baseCount(Habit habit, LocalDate weekStart) {
        return baseCounts.get(habit).getOrDefault(weekStart, 0);
    }

    private static boolean inWeek(LocalDate day, LocalDate weekStart) {
        return !day.isBefore(weekStart) && !day.isAfter(weekStart.plusDays(6));
    }

    private double computeSaude(LocalDate firstWeek, LocalDate currentWeek) {
        Rules.Saude r = rules.saude();
        double value = r.start();
        boolean previousWithoutWorkout = false;
        for (LocalDate weekStart = firstWeek; !weekStart.isAfter(currentWeek); weekStart = weekStart.plusWeeks(1)) {
            if (!today.isAfter(weekStart.plusDays(6))) {
                break;
            }
            double delta = 0;
            int recorded = recordedNights.getOrDefault(weekStart, 0);
            int goodNights = baseCount(Habit.SLEEP, weekStart);
            if (recorded >= r.veryBadMinRecorded() && goodNights <= r.veryBadMaxGood()) {
                delta += r.veryBadSleepWeek();
            }
            boolean withoutWorkout = baseCount(Habit.TRAINING, weekStart) == 0;
            if (withoutWorkout && previousWithoutWorkout) {
                delta += r.noWorkoutSecondWeek();
            }
            previousWithoutWorkout = withoutWorkout;
            // A folga counts for the habit's goal and its own earning only: Saude moves on the real records.
            if (baseCount(Habit.SLEEP, weekStart) >= settings.target(Habit.SLEEP, weekStart)) {
                delta += r.goodWeek();
            }
            if (baseCount(Habit.TRAINING, weekStart) >= settings.target(Habit.TRAINING, weekStart)) {
                delta += r.goodWeek();
            }
            double after = Math.max(0, Math.min(100, value + delta));
            saudeChange.put(weekStart, after - value);
            saudeAfterWeek.put(weekStart, after);
            value = after;
        }
        return value;
    }

    /** The week of {@code habit} starting on {@code weekStart}; an unjudged earlier week is counted without folgas. */
    public HabitWeek week(Habit habit, LocalDate weekStart) {
        HabitWeek judged = weeks.get(habit).get(weekStart);
        if (judged != null) {
            return judged;
        }
        int count = baseCount(habit, weekStart);
        int target = settings.target(habit, weekStart);
        return new HabitWeek(
                habit,
                weekStart,
                count,
                target,
                count >= target,
                today.isAfter(weekStart.plusDays(6)),
                List.of(),
                List.of(),
                0);
    }

    public List<HabitWeek> weeksOf(Habit habit) {
        return List.copyOf(weeks.get(habit).values());
    }

    /** Folgas held for the habit as of today. */
    public int balance(Habit habit) {
        return balance.get(habit);
    }

    /** Good weeks in a row up to the last closed week. */
    public int streak(Habit habit) {
        return streak.get(habit);
    }

    public List<Milestone> milestones() {
        return List.copyOf(milestones);
    }

    /** What Saúde moved when the week of {@code weekStart} closed; empty while it is open or before the first record. */
    public OptionalDouble saudeChange(LocalDate weekStart) {
        Double change = saudeChange.get(weekStart);
        return change == null ? OptionalDouble.empty() : OptionalDouble.of(change);
    }

    /** Saúde at the end of the week of {@code weekStart}; empty while the week is open or before the first record. */
    public OptionalDouble saudeAfter(LocalDate weekStart) {
        Double value = saudeAfterWeek.get(weekStart);
        return value == null ? OptionalDouble.empty() : OptionalDouble.of(value);
    }

    public double saude() {
        return saude;
    }

    /** Whether a day already counts toward the habit's goal without a folga. */
    public boolean dayCounts(Habit habit, LocalDate day) {
        return countingDays.get(habit).contains(day);
    }

    /** Why a folga cannot be spent on {@code day}, in the order the rules list them; empty when it can. */
    public Optional<FolgaRefusal> folgaRefusal(Habit habit, LocalDate day) {
        if (balance(habit) < 1) {
            return Optional.of(
                    new FolgaRefusal("no-folga-available", "Sem folga de " + habit.label() + " disponível."));
        }
        LocalDate currentWeek = weekStartOf(today, rules);
        boolean inCurrentWeek = inWeek(day, currentWeek);
        boolean inPreviousWeek = today.getDayOfWeek() == rules.week().start() && inWeek(day, currentWeek.minusWeeks(1));
        if (!inCurrentWeek && !inPreviousWeek) {
            return Optional.of(new FolgaRefusal(
                    "folga-outside-window", "Folga só vale para esta semana (ou a anterior, até domingo)."));
        }
        if (dayCounts(habit, day)) {
            return Optional.of(new FolgaRefusal("day-already-counts", "Esse dia já conta para a meta."));
        }
        return Optional.empty();
    }
}
