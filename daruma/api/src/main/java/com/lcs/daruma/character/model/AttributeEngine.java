package com.lcs.daruma.character.model;

import com.lcs.daruma.reading.model.KnowledgeArea;
import com.lcs.daruma.training.model.Equipment;
import com.lcs.daruma.training.model.Exercise;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.TreeMap;
import java.util.function.DoubleUnaryOperator;
import org.jspecify.annotations.Nullable;

/**
 * The attributes that move in months, each computed as of a day so the 12-month series reuses the same rules. Measured values (the strength estimate, VO2max) are never changed by the game's status: only detraining, a fact of the
 * body, lowers them.
 */
public final class AttributeEngine {

    private static final int MONTHS = 12;
    private static final double ROUNDING_TOLERANCE = 1e-9;
    private static final int MAX_ROUNDING_STEPS = 5;
    private static final int[] AGE_BANDS = {20, 30, 40, 50, 60, 70};

    private final Map<LocalDate, NightScore> nights;
    private final List<WorkoutInput> sessions;
    private final List<ReadingInput> readings;
    private final Map<Long, BookInput> books = new HashMap<>();
    private final List<WeightInput> weights;
    private final List<Vo2Input> vo2max;
    private final ProfileInput profile;
    private final Rules rules;

    public AttributeEngine(
            Map<LocalDate, NightScore> nights,
            List<WorkoutInput> sessions,
            List<ReadingInput> readings,
            List<BookInput> books,
            List<WeightInput> weights,
            List<Vo2Input> vo2max,
            ProfileInput profile,
            Rules rules) {
        this.nights = nights;
        this.sessions = sessions;
        this.readings = readings;
        books.forEach(book -> this.books.put(book.id(), book));
        this.weights = weights;
        this.vo2max = vo2max;
        this.profile = profile;
        this.rules = rules;
    }

    /** Epley's estimate of the one-rep max for 1 to {@code maxReps} reps; the load itself for one rep. */
    public static OptionalDouble epley(double totalKg, int reps, int maxReps) {
        if (reps < 1 || reps > maxReps) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(reps == 1 ? totalKg : totalKg * (1 + reps / 30.0));
    }

    /** Mean night points x 100 / 3 over the last 90 days, from 7 recorded nights. */
    public Vigor vigor(LocalDate asOf) {
        Rules.Attributes r = rules.attributes();
        LocalDate from = asOf.minusDays(r.vigorDays() - 1L);
        int count = 0;
        int points = 0;
        for (NightScore night : nights.values()) {
            LocalDate date = night.night().night();
            if (!date.isBefore(from) && !date.isAfter(asOf)) {
                count++;
                points += night.points();
            }
        }
        if (count < r.vigorMinNights()) {
            return new Vigor(OptionalDouble.empty(), count, Optional.empty(), OptionalDouble.empty());
        }
        double value = points * 100.0 / (3 * count);
        Level level = Ladder.level(value, starts());
        OptionalDouble next = Ladder.nextStart(level, starts());
        return new Vigor(
                OptionalDouble.of(value),
                count,
                Optional.of(level),
                next.isPresent()
                        ? OptionalDouble.of(ceilTenth(next.getAsDouble(), level, position -> position))
                        : OptionalDouble.empty());
    }

    private List<Double> starts() {
        return rules.levels().tierStarts();
    }

    /**
     * Rounds up to 0.1 and then ranks the rounded value again, adding a tenth while it does not leave {@code current}:
     * the inverse of a ruler can land a float hair under a division start.
     */
    private double ceilTenth(double value, Level current, DoubleUnaryOperator toPosition) {
        double rounded = Math.ceil(value * 10 - ROUNDING_TOLERANCE) / 10;
        for (int i = 0; i < MAX_ROUNDING_STEPS && !reaches(current, toPosition.applyAsDouble(rounded)); i++) {
            rounded = Math.round((rounded + 0.1) * 10) / 10.0;
        }
        return rounded;
    }

    private boolean reaches(Level current, double position) {
        return Ladder.level(position, starts()).step() > current.step();
    }

    /**
     * Força from bilateral sets of 1 to {@code epleyMaxReps} reps of the ruler lifts: each lift's best estimate of the
     * window (else the last session's) after detraining, over bodyweight and against the sex standard. A bodyweight
     * lift (barra fixa) adds the bodyweight in force on the session day to its load. A ruler lift with sets only above
     * the cap is listed with {@code needsShortSet}.
     */
    public Forca forca(LocalDate asOf) {
        Rules.Attributes r = rules.attributes();
        OptionalDouble bodyweight = latestWeight(asOf);
        OptionalDouble age = ageOn(asOf);
        boolean profileMissing = bodyweight.isEmpty() || age.isEmpty() || profile == null || profile.sex() == null;
        List<LiftResult> lifts = new ArrayList<>();
        List<Double> positions = new ArrayList<>();
        for (Exercise lift : Exercise.values()) {
            if (!lift.rulerLift()) {
                continue;
            }
            Optional<Measured> measured = detrainedEstimate(lift, asOf);
            if (measured.isEmpty()) {
                lastBilateralSet(lift, asOf)
                        .ifPresent(day -> lifts.add(new LiftResult(
                                lift,
                                Optional.empty(),
                                day,
                                OptionalDouble.empty(),
                                Optional.empty(),
                                OptionalDouble.empty(),
                                true)));
                continue;
            }
            SourceSet source = measured.get().source();
            if (profileMissing) {
                lifts.add(new LiftResult(
                        lift,
                        Optional.of(source),
                        measured.get().lastDay(),
                        OptionalDouble.empty(),
                        Optional.empty(),
                        OptionalDouble.empty(),
                        false));
                continue;
            }
            double ageFactor = 1 + r.ageFactorPerYear() * Math.max(0, age.getAsDouble() - r.ageFactorFromYears());
            double weight = bodyweight.getAsDouble();
            double ratio = measured.get().estimate() / weight * ageFactor;
            Ruler ruler = liftRuler(lift);
            Level level = Ladder.level(ruler.position(ratio), starts());
            positions.add(level.position());
            lifts.add(new LiftResult(
                    lift,
                    Optional.of(source),
                    measured.get().lastDay(),
                    OptionalDouble.of(ratio),
                    Optional.of(level),
                    nextKg(ruler, level, source, weight, ageFactor),
                    false));
        }
        if (positions.isEmpty()) {
            return new Forca(lifts, Optional.empty(), profileMissing);
        }
        double mean =
                positions.stream().mapToDouble(Double::doubleValue).average().orElseThrow();
        return new Forca(lifts, Optional.of(Ladder.level(mean, starts())), profileMissing);
    }

    /** The ratio ruler of a lift: 0 to the Elite multiple, then up to {@code strengthTopFactor} times Elite at 100. */
    private Ruler liftRuler(Exercise lift) {
        Rules.Levels l = rules.levels();
        List<Double> multiples = rules.standards().strength().get(lift).get(profile.sex());
        List<Double> values = new ArrayList<>();
        values.add(0.0);
        values.addAll(multiples);
        values.add(multiples.get(multiples.size() - 1) * l.strengthTopFactor());
        List<Double> positions = new ArrayList<>();
        positions.add(0.0);
        positions.addAll(l.strengthPercentiles());
        positions.add(100.0);
        return new Ruler(values, positions);
    }

    /**
     * The load, at the source set's reps, that reaches the next division: the ruler inverted at its start, as a fresh set
     * (no detraining), rounded up to the progression step; for a bodyweight lift the load added to the body.
     */
    private OptionalDouble nextKg(Ruler ruler, Level level, SourceSet source, double bodyweight, double ageFactor) {
        OptionalDouble start = Ladder.nextStart(level, starts());
        if (start.isEmpty()) {
            return OptionalDouble.empty();
        }
        double estimate = ruler.value(start.getAsDouble()) * bodyweight / ageFactor;
        double load = source.reps() == 1 ? estimate : estimate / (1 + source.reps() / 30.0);
        if (source.bodyweight()) {
            load = Math.max(0, load - bodyweight);
        }
        double step = rules.progression().stepKg();
        double rounded = Math.ceil(load / step - ROUNDING_TOLERANCE) * step;
        // The inverse can land a float hair under the start: rank the rounded load again and add a step until it
        // reaches.
        for (int i = 0; i < MAX_ROUNDING_STEPS; i++) {
            double lifted = source.bodyweight() ? rounded + bodyweight : rounded;
            double forward = source.reps() == 1 ? lifted : lifted * (1 + source.reps() / 30.0);
            if (reaches(level, ruler.position(forward / bodyweight * ageFactor))) {
                break;
            }
            rounded += step;
        }
        return OptionalDouble.of(rounded);
    }

    /** A ruler lift's estimated 1RM with the set it came from. */
    private record Estimate(double value, SourceSet source) {}

    /** A ruler lift's estimate after detraining, the set it came from and the day of its last measured set. */
    private record Measured(double estimate, SourceSet source, LocalDate lastDay) {}

    /** The lift's estimate after detraining and its source set; the best of 60 days, else the last session's. */
    private Optional<Measured> detrainedEstimate(Exercise lift, LocalDate asOf) {
        Rules.Attributes r = rules.attributes();
        LocalDate windowStart = asOf.minusDays(r.e1rmWindowDays() - 1L);
        Estimate bestInWindow = null;
        LocalDate lastDay = null;
        Estimate lastDayBest = null;
        for (WorkoutInput session : sessions) {
            if (session.day().isAfter(asOf)) {
                continue;
            }
            Optional<Estimate> found = bestEstimate(session, lift);
            if (found.isEmpty()) {
                continue;
            }
            Estimate sessionBest = found.get();
            if (!session.day().isBefore(windowStart)) {
                bestInWindow = better(bestInWindow, sessionBest);
            }
            if (lastDay == null || session.day().isAfter(lastDay)) {
                lastDay = session.day();
                lastDayBest = sessionBest;
            } else if (session.day().equals(lastDay)) {
                lastDayBest = better(lastDayBest, sessionBest);
            }
        }
        if (lastDay == null) {
            return Optional.empty();
        }
        Estimate best = bestInWindow != null ? bestInWindow : lastDayBest;
        long weeks = ChronoUnit.DAYS.between(lastDay, asOf) / 7;
        long beyond = Math.max(0, weeks - r.forcaGraceWeeks());
        double factor = Math.max(r.forcaFloor(), 1 - r.forcaDecayPerWeek() * beyond);
        return Optional.of(new Measured(best.value() * factor, best.source(), lastDay));
    }

    private static Estimate better(@Nullable Estimate current, Estimate candidate) {
        return current == null || candidate.value() > current.value() ? candidate : current;
    }

    /**
     * The session's best estimate of a ruler lift for Força, from bilateral sets of 1 to {@code epleyMaxReps} reps
     * (unilateral sets left out, TRR-03 AC3); a bodyweight lift counts the bodyweight in force on the day.
     */
    private Optional<Estimate> bestEstimate(WorkoutInput session, Exercise exercise) {
        boolean bodyweightLift = exercise.equipment() == Equipment.PESO_CORPORAL;
        double body = bodyweightLift ? bodyweightOn(session.day()) : 0;
        Estimate best = null;
        for (SetInput set : session.sets()) {
            if (set.exercise() != exercise || set.unilateral() || set.warmup()) {
                continue;
            }
            OptionalDouble value =
                    epley(body + set.totalKg(), set.reps(), rules.attributes().epleyMaxReps());
            if (value.isPresent()) {
                best = better(
                        best,
                        new Estimate(value.getAsDouble(), new SourceSet(set.totalKg(), set.reps(), bodyweightLift)));
            }
        }
        return Optional.ofNullable(best);
    }

    /** The day of the lift's last bilateral set of any reps, for a lift that has no set within the rep cap. */
    private Optional<LocalDate> lastBilateralSet(Exercise lift, LocalDate asOf) {
        return sessions.stream()
                .filter(s -> !s.day().isAfter(asOf))
                .filter(s ->
                        s.sets().stream().anyMatch(set -> set.exercise() == lift && !set.unilateral() && !set.warmup()))
                .map(WorkoutInput::day)
                .max(Comparator.naturalOrder());
    }

    /** The bodyweight in force on the day, else the first one recorded after it; 0 with none recorded. */
    private double bodyweightOn(LocalDate day) {
        OptionalDouble before = latestWeight(day);
        if (before.isPresent()) {
            return before.getAsDouble();
        }
        return weights.stream()
                .min(Comparator.comparing(WeightInput::day))
                .map(WeightInput::kg)
                .orElse(0.0);
    }

    public Resistencia resistencia(LocalDate asOf) {
        Rules.Attributes r = rules.attributes();
        boolean missing = profile == null || profile.sex() == null || profile.birthDate() == null;
        Vo2Input latest = null;
        for (Vo2Input measure : vo2max) {
            if (!measure.day().isAfter(asOf) && (latest == null || measure.day().isAfter(latest.day()))) {
                latest = measure;
            }
        }
        if (latest == null) {
            return new Resistencia(
                    OptionalDouble.empty(), null, null, false, Optional.empty(), OptionalDouble.empty(), missing);
        }
        LocalDate lastSession = latest.day();
        for (WorkoutInput session : sessions) {
            if (!session.day().isAfter(asOf) && session.day().isAfter(lastSession)) {
                lastSession = session.day();
            }
        }
        long weeks = ChronoUnit.DAYS.between(lastSession, asOf) / 7;
        long beyond = Math.max(0, weeks - r.resistenciaGraceWeeks());
        double value = latest.value() * Math.max(r.resistenciaFloor(), 1 - r.resistenciaDecayPerWeek() * beyond);
        boolean stale = ChronoUnit.DAYS.between(latest.day(), asOf) > r.staleVo2maxDays();
        Optional<Ruler> ruler = missing ? Optional.empty() : Optional.of(vo2Ruler(asOf));
        Optional<Level> level = ruler.map(rl -> Ladder.level(rl.position(value), starts()));
        OptionalDouble next = level.isPresent() ? Ladder.nextStart(level.get(), starts()) : OptionalDouble.empty();
        return new Resistencia(
                OptionalDouble.of(value),
                latest.source(),
                latest.day(),
                stale,
                level,
                next.isPresent()
                        ? OptionalDouble.of(
                                ceilTenth(ruler.get().value(next.getAsDouble()), level.get(), ruler.get()::position))
                        : OptionalDouble.empty(),
                missing);
    }

    /** The VO2max ruler of the sex and age band: the floor, the Cooper points, then {@code vo2TopFactor} times the last. */
    private Ruler vo2Ruler(LocalDate asOf) {
        Rules.Levels l = rules.levels();
        double age = ageOn(asOf).orElseThrow();
        int band = AGE_BANDS[0];
        for (int start : AGE_BANDS) {
            if (age >= start) {
                band = start;
            }
        }
        List<Double> cooper = rules.standards().vo2max().get(profile.sex()).get(band);
        List<Double> values = new ArrayList<>();
        values.add(l.vo2FloorMlKgMin());
        values.addAll(cooper);
        values.add(cooper.get(cooper.size() - 1) * l.vo2TopFactor());
        List<Double> positions = new ArrayList<>();
        positions.add(0.0);
        positions.addAll(l.vo2Percentiles());
        positions.add(100.0);
        return new Ruler(values, positions);
    }

    /** Pages in total and per area, and the level of the pages read in the last {@code sabedoriaDays} days. */
    public Sabedoria sabedoria(LocalDate asOf) {
        Rules.Levels l = rules.levels();
        LocalDate yearFrom = asOf.minusDays(l.sabedoriaDays() - 1L);
        Map<KnowledgeArea, Integer> byArea = new EnumMap<>(KnowledgeArea.class);
        Map<Long, Integer> byBook = new HashMap<>();
        int total = 0;
        int year = 0;
        for (ReadingInput reading : readings) {
            BookInput book = books.get(reading.bookId());
            if (reading.day().isAfter(asOf) || book == null) {
                continue;
            }
            total += reading.pages();
            if (!reading.day().isBefore(yearFrom)) {
                year += reading.pages();
            }
            byArea.merge(book.area(), reading.pages(), Integer::sum);
            byBook.merge(book.id(), reading.pages(), Integer::sum);
        }
        int finished = (int) byBook.entrySet().stream()
                .filter(e -> e.getValue() >= books.get(e.getKey()).totalPages())
                .count();
        List<Double> positions = new ArrayList<>(starts());
        positions.add(100.0);
        Ruler ruler = new Ruler(l.sabedoriaPages(), positions);
        Level level = Ladder.level(ruler.position(year), starts());
        OptionalDouble next = Ladder.nextStart(level, starts());
        return new Sabedoria(
                total,
                year,
                byArea,
                finished,
                level,
                next.isPresent()
                        ? OptionalInt.of((int) Math.ceil(ruler.value(next.getAsDouble()) - ROUNDING_TOLERANCE))
                        : OptionalInt.empty());
    }

    /**
     * The heaviest set per progression line (exercise, machine and side; a bilateral ruler lift across gyms), ties
     * broken by more reps, the longest run of good nights and the most pages in a day.
     */
    public List<PersonalRecord> records(LocalDate asOf) {
        Map<Line, PersonalRecord> best = new LinkedHashMap<>();
        List<WorkoutInput> ordered = sessions.stream()
                .filter(s -> !s.day().isAfter(asOf))
                .sorted(Comparator.comparing(WorkoutInput::day))
                .toList();
        for (WorkoutInput session : ordered) {
            bestPerLine(session).forEach((line, set) -> {
                PersonalRecord current = best.get(line);
                if (current == null || heavier(set.kg(), set.reps(), current.value(), current.reps())) {
                    best.put(
                            line,
                            new PersonalRecord(
                                    RecordKind.HEAVIEST_SET,
                                    line.exercise(),
                                    line.gym(),
                                    line.machine(),
                                    line.unilateral(),
                                    set.kg(),
                                    set.reps(),
                                    session.day()));
                }
            });
        }
        List<PersonalRecord> records = new ArrayList<>(best.values());
        records.sort(Comparator.comparing(PersonalRecord::exercise)
                .thenComparing(r -> String.valueOf(r.gym()))
                .thenComparing(r -> String.valueOf(r.machine()))
                .thenComparing(PersonalRecord::unilateral));
        longestGoodRun(asOf).ifPresent(records::add);
        mostPagesInADay(asOf).ifPresent(records::add);
        return records;
    }

    /** Whether a set beats another: a heavier total load or, at the same load, more reps. */
    public static boolean heavier(double kg, int reps, double otherKg, int otherReps) {
        return kg > otherKg || (kg == otherKg && reps > otherReps);
    }

    /**
     * One progression line: an exercise on one machine and side; a bilateral ruler lift is one line across gyms
     * ({@code gym}, {@code machineId} and {@code machine} unset) (TRR-02 AC6, TRR-03 AC2, D17).
     */
    private record Line(
            Exercise exercise,
            @Nullable String gym,
            long machineId,
            @Nullable String machine,
            boolean unilateral) {

        static Line of(WorkoutInput session, SetInput set) {
            if (set.exercise().rulerLift() && !set.unilateral()) {
                return new Line(set.exercise(), null, 0, null, false);
            }
            return new Line(set.exercise(), session.gym(), set.machineId(), set.machine(), set.unilateral());
        }
    }

    /** A set as lifted: its total load and reps. */
    private record Lifted(double kg, int reps) {}

    /**
     * The session's heaviest working set per line, ties broken by more reps; unilateral sets on lines of their own,
     * warm-ups left out.
     */
    private static Map<Line, Lifted> bestPerLine(WorkoutInput session) {
        Map<Line, Lifted> best = new LinkedHashMap<>();
        for (SetInput set : session.sets()) {
            if (set.totalKg() <= 0 || set.warmup()) {
                continue;
            }
            best.merge(
                    Line.of(session, set),
                    new Lifted(set.totalKg(), set.reps()),
                    (a, c) -> heavier(c.kg(), c.reps(), a.kg(), a.reps()) ? c : a);
        }
        return best;
    }

    private Optional<PersonalRecord> longestGoodRun(LocalDate asOf) {
        int bestLength = 0;
        LocalDate bestEnd = null;
        int run = 0;
        LocalDate previous = null;
        for (NightScore night : new TreeMap<>(nights).values()) {
            LocalDate date = night.night().night();
            if (date.isAfter(asOf)) {
                break;
            }
            run = night.good() ? (previous != null && previous.plusDays(1).equals(date) ? run + 1 : 1) : 0;
            previous = night.good() ? date : null;
            if (run > bestLength) {
                bestLength = run;
                bestEnd = date;
            }
        }
        return bestLength == 0
                ? Optional.empty()
                : Optional.of(
                        new PersonalRecord(RecordKind.GOOD_NIGHT_RUN, null, null, null, false, bestLength, 0, bestEnd));
    }

    private Optional<PersonalRecord> mostPagesInADay(LocalDate asOf) {
        Map<LocalDate, Integer> perDay = new TreeMap<>();
        readings.stream()
                .filter(reading -> !reading.day().isAfter(asOf))
                .forEach(reading -> perDay.merge(reading.day(), reading.pages(), Integer::sum));
        PersonalRecord best = null;
        for (Map.Entry<LocalDate, Integer> day : perDay.entrySet()) {
            if (best == null || day.getValue() > best.value()) {
                best = new PersonalRecord(
                        RecordKind.PAGES_IN_A_DAY, null, null, null, false, day.getValue(), 0, day.getKey());
            }
        }
        return Optional.ofNullable(best);
    }

    /** The level of each attribute at the end of each of the last 12 months, the current one ending {@code today}. */
    public MonthlySeries monthlySeries(LocalDate today) {
        List<Optional<Level>> vigor = new ArrayList<>();
        List<Optional<Level>> forca = new ArrayList<>();
        List<Optional<Level>> resistencia = new ArrayList<>();
        List<Optional<Level>> sabedoria = new ArrayList<>();
        for (int back = MONTHS - 1; back >= 0; back--) {
            LocalDate end = YearMonth.from(today).minusMonths(back).atEndOfMonth();
            LocalDate day = end.isAfter(today) ? today : end;
            vigor.add(vigor(day).level());
            forca.add(forca(day).level());
            resistencia.add(resistencia(day).level());
            sabedoria.add(Optional.of(sabedoria(day).level()));
        }
        return new MonthlySeries(vigor, forca, resistencia, sabedoria);
    }

    /**
     * The heaviest total load per session day of each exercise, one line per machine and side; a bilateral ruler lift
     * keeps one line across gyms (TRR-02 AC6, TRR-03 AC2).
     */
    public List<ExerciseProgression> progression() {
        Map<Line, Map<LocalDate, Double>> series = new LinkedHashMap<>();
        for (WorkoutInput session : sessions) {
            bestPerLine(session)
                    .forEach((line, set) -> series.computeIfAbsent(line, k -> new TreeMap<>())
                            .merge(session.day(), set.kg(), Math::max));
        }
        List<ExerciseProgression> result = new ArrayList<>();
        series.forEach((line, days) -> {
            List<ProgressPoint> points = new ArrayList<>();
            days.forEach((day, kg) -> points.add(new ProgressPoint(day, kg)));
            result.add(new ExerciseProgression(line.exercise(), line.gym(), line.machine(), line.unilateral(), points));
        });
        result.sort(Comparator.comparing(ExerciseProgression::exercise)
                .thenComparing(p -> String.valueOf(p.gym()))
                .thenComparing(p -> String.valueOf(p.machine()))
                .thenComparing(ExerciseProgression::unilateral));
        return result;
    }

    private OptionalDouble latestWeight(LocalDate asOf) {
        WeightInput latest = null;
        for (WeightInput weight : weights) {
            if (!weight.day().isAfter(asOf) && (latest == null || weight.day().isAfter(latest.day()))) {
                latest = weight;
            }
        }
        return latest == null ? OptionalDouble.empty() : OptionalDouble.of(latest.kg());
    }

    private OptionalDouble ageOn(LocalDate day) {
        if (profile == null || profile.birthDate() == null) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of((double) ChronoUnit.YEARS.between(profile.birthDate(), day));
    }
}
