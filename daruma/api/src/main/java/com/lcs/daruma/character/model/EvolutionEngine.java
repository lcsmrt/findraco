package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.TreeMap;

/**
 * Evolução: per progression line, the estimated strength of each session with its error band, the line of the best
 * estimate of the last 60 days, and the record table. Warm-up sets never count. A bodyweight exercise's sets weigh the
 * bodyweight in force on the session day plus what was added.
 */
public final class EvolutionEngine {

    /** The line and the headline look back this many days, the day itself included. */
    static final int WINDOW_DAYS = 60;

    static final int RECENT_RECORDS = 5;

    private final List<WorkoutInput> sessions;
    private final List<WeightInput> weights;

    public EvolutionEngine(List<WorkoutInput> sessions, List<WeightInput> weights) {
        this.sessions = sessions.stream()
                .sorted(Comparator.comparing(WorkoutInput::day))
                .toList();
        this.weights = weights;
    }

    /** A working set as the line reads it: its day, as told, and the total its estimate weighs. */
    private record Lifted(LocalDate day, double kg, int reps, int sets, double totalKg, OptionalDouble bodyweight) {}

    /** Every line with a working set, in the lines' order, as of {@code today}. */
    public List<ExerciseEvolution> lines(LocalDate today) {
        Map<ProgressionLine, List<Lifted>> byLine = new TreeMap<>(ProgressionLine.ORDER);
        boolean noWeight = weights.isEmpty();
        for (WorkoutInput session : sessions) {
            for (SetInput set : session.sets()) {
                if (set.warmup()) {
                    continue;
                }
                boolean bodyweight = set.exercise().bodyweight();
                if (!bodyweight && set.totalKg() <= 0) {
                    continue;
                }
                OptionalDouble body = bodyweight && !noWeight
                        ? OptionalDouble.of(bodyweightOn(session.day()))
                        : OptionalDouble.empty();
                double total = set.totalKg() + body.orElse(0);
                byLine.computeIfAbsent(ProgressionLine.of(session, set), k -> new ArrayList<>())
                        .add(new Lifted(
                                session.day(),
                                bodyweight ? set.addedKg() : set.totalKg(),
                                set.reps(),
                                set.sets(),
                                total,
                                body));
            }
        }
        List<ExerciseEvolution> result = new ArrayList<>();
        byLine.forEach((line, lifted) -> {
            boolean missing = line.exercise().bodyweight() && noWeight;
            List<Lifted> estimable = missing ? List.of() : lifted;
            result.add(new ExerciseEvolution(
                    line.exercise(),
                    line.gym(),
                    line.machine(),
                    line.unilateral(),
                    missing,
                    view(estimable, RepFilter.UP_TO_TEN, today),
                    view(estimable, RepFilter.ALL, today),
                    records(lifted)));
        });
        return result;
    }

    /** The newest records across {@code lines}, newest first, ties in the lines' order and fewest reps first. */
    public static List<RecentRecord> recentRecords(List<ExerciseEvolution> lines) {
        List<RecentRecord> all = new ArrayList<>();
        lines.forEach(line -> line.records().forEach(record -> all.add(new RecentRecord(line, record))));
        return all.stream()
                .sorted(Comparator.comparing((RecentRecord r) -> r.record().day())
                        .reversed())
                .limit(RECENT_RECORDS)
                .toList();
    }

    private static StrengthView view(List<Lifted> lifted, RepFilter filter, LocalDate today) {
        Map<LocalDate, Lifted> bestPerDay = new TreeMap<>();
        int hidden = 0;
        for (Lifted set : lifted) {
            if (!filter.admits(set.reps())) {
                hidden += set.sets();
                continue;
            }
            bestPerDay.merge(set.day(), set, (a, b) -> estimate(b) > estimate(a) ? b : a);
        }
        List<Lifted> days = new ArrayList<>(bestPerDay.values());
        List<StrengthPoint> points = new ArrayList<>();
        for (Lifted set : days) {
            double line = days.stream()
                    .filter(other -> !other.day().isAfter(set.day()) && inWindow(other.day(), set.day()))
                    .mapToDouble(EvolutionEngine::estimate)
                    .max()
                    .orElseThrow();
            points.add(new StrengthPoint(
                    set.day(),
                    estimate(set),
                    Strength.low(set.totalKg(), set.reps()),
                    Strength.high(set.totalKg(), set.reps()),
                    line,
                    set.kg(),
                    set.reps(),
                    set.bodyweight()));
        }
        if (points.isEmpty()) {
            return new StrengthView(List.of(), Optional.empty(), false, OptionalDouble.empty(), hidden);
        }
        Optional<StrengthPoint> fresh = points.stream()
                .filter(point -> !point.day().isAfter(today) && inWindow(point.day(), today))
                .max(Comparator.comparingDouble(StrengthPoint::estimateKg));
        StrengthPoint headline = fresh.orElse(points.getLast());
        OptionalDouble change = points.size() < 2
                ? OptionalDouble.empty()
                : OptionalDouble.of(headline.estimateKg() - points.getFirst().estimateKg());
        return new StrengthView(List.copyOf(points), Optional.of(headline), fresh.isEmpty(), change, hidden);
    }

    /** Whether {@code day} falls within the 60 days that end on {@code end}. */
    private static boolean inWindow(LocalDate day, LocalDate end) {
        return day.isAfter(end.minusDays(WINDOW_DAYS));
    }

    private static double estimate(Lifted set) {
        return Strength.estimate(set.totalKg(), set.reps());
    }

    /** Per reps the heaviest load as told (the earliest on a tie), without a row that more reps match or beat. */
    private static List<RepRecord> records(List<Lifted> lifted) {
        Map<Integer, RepRecord> best = new TreeMap<>();
        for (Lifted set : lifted) {
            best.merge(
                    set.reps(),
                    new RepRecord(set.reps(), set.kg(), set.day()),
                    (current, candidate) -> candidate.kg() > current.kg()
                                    || (candidate.kg() == current.kg()
                                            && candidate.day().isBefore(current.day()))
                            ? candidate
                            : current);
        }
        List<RepRecord> rows = new ArrayList<>(best.values());
        return rows.stream()
                .filter(row -> rows.stream().noneMatch(other -> other.reps() > row.reps() && other.kg() >= row.kg()))
                .toList();
    }

    /** The bodyweight in force on the day, else the first one recorded after it. */
    private double bodyweightOn(LocalDate day) {
        return weights.stream()
                .filter(weight -> !weight.day().isAfter(day))
                .max(Comparator.comparing(WeightInput::day))
                .or(() -> weights.stream().min(Comparator.comparing(WeightInput::day)))
                .map(WeightInput::kg)
                .orElseThrow();
    }
}
