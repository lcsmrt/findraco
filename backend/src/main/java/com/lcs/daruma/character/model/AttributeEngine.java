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
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;

/**
 * The attributes that move in months, each computed as of a day so the 30-day change and the 12-month series reuse the
 * same rules. Measured values (the strength estimate, VO2max) are never changed by the game's status: only detraining, a fact of the
 * body, lowers them.
 */
public final class AttributeEngine {

    private static final List<String> VIGOR_TIERS = List.of("Fraco", "Regular", "Bom", "Ótimo", "Excelente");
    private static final List<String> FORCA_TIERS =
            List.of("Sem nível", "Iniciante", "Novato", "Intermediário", "Avançado", "Elite");
    private static final List<String> RESISTENCIA_TIERS = List.of("Fraco", "Regular", "Bom", "Excelente", "Superior");
    private static final int MONTHS = 12;
    private static final int CHANGE_DAYS = 30;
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
            return new Vigor(OptionalDouble.empty(), count, Optional.empty());
        }
        double value = points * 100.0 / (3 * count);
        return new Vigor(
                OptionalDouble.of(value), count, Optional.of(Tiering.rank(value, r.vigorTiers(), VIGOR_TIERS)));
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
                                lift, Optional.empty(), day, OptionalDouble.empty(), Optional.empty(), true)));
                continue;
            }
            OptionalDouble ratio = OptionalDouble.empty();
            Optional<Tier> tier = Optional.empty();
            if (!profileMissing) {
                double ageFactor = 1 + r.ageFactorPerYear() * Math.max(0, age.getAsDouble() - r.ageFactorFromYears());
                double value = measured.get().estimate() / bodyweight.getAsDouble() * ageFactor;
                ratio = OptionalDouble.of(value);
                tier = Optional.of(Tiering.rank(
                        value, rules.standards().strength().get(lift).get(profile.sex()), FORCA_TIERS));
                positions.add(tier.get().position());
            }
            lifts.add(new LiftResult(
                    lift, Optional.of(measured.get().source()), measured.get().lastDay(), ratio, tier, false));
        }
        if (positions.isEmpty()) {
            return new Forca(lifts, OptionalDouble.empty(), Optional.empty(), profileMissing);
        }
        double overall =
                positions.stream().mapToDouble(Double::doubleValue).average().orElseThrow();
        return new Forca(
                lifts, OptionalDouble.of(overall), Optional.of(Tiering.fromPosition(overall, FORCA_TIERS)), false);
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
            if (set.exercise() != exercise || set.unilateral()) {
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
                .filter(s -> s.sets().stream().anyMatch(set -> set.exercise() == lift && !set.unilateral()))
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
        Vo2Input latest = null;
        for (Vo2Input measure : vo2max) {
            if (!measure.day().isAfter(asOf) && (latest == null || measure.day().isAfter(latest.day()))) {
                latest = measure;
            }
        }
        if (latest == null) {
            return new Resistencia(OptionalDouble.empty(), null, null, false, Optional.empty());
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
        return new Resistencia(OptionalDouble.of(value), latest.source(), latest.day(), stale, ratingOf(value, asOf));
    }

    private Optional<Tier> ratingOf(double value, LocalDate asOf) {
        OptionalDouble age = ageOn(asOf);
        if (age.isEmpty() || profile == null || profile.sex() == null) {
            return Optional.empty();
        }
        int band = AGE_BANDS[0];
        for (int start : AGE_BANDS) {
            if (age.getAsDouble() >= start) {
                band = start;
            }
        }
        return Optional.of(Tiering.rank(
                value, rules.standards().vo2max().get(profile.sex()).get(band), RESISTENCIA_TIERS));
    }

    public Sabedoria sabedoria(LocalDate asOf) {
        Map<KnowledgeArea, Integer> byArea = new EnumMap<>(KnowledgeArea.class);
        Map<Long, Integer> byBook = new HashMap<>();
        int total = 0;
        for (ReadingInput reading : readings) {
            BookInput book = books.get(reading.bookId());
            if (reading.day().isAfter(asOf) || book == null) {
                continue;
            }
            total += reading.pages();
            byArea.merge(book.area(), reading.pages(), Integer::sum);
            byBook.merge(book.id(), reading.pages(), Integer::sum);
        }
        int finished = (int) byBook.entrySet().stream()
                .filter(e -> e.getValue() >= books.get(e.getKey()).totalPages())
                .count();
        return new Sabedoria(total, byArea, finished);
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

    /** The session's heaviest set per line, ties broken by more reps; unilateral sets on lines of their own. */
    private static Map<Line, Lifted> bestPerLine(WorkoutInput session) {
        Map<Line, Lifted> best = new LinkedHashMap<>();
        for (SetInput set : session.sets()) {
            if (set.totalKg() <= 0) {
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

    /** The change of each attribute against {@code asOf - 30 days}. */
    public AttributeChanges changes(LocalDate asOf) {
        LocalDate before = asOf.minusDays(CHANGE_DAYS);
        return new AttributeChanges(
                difference(vigor(asOf).value(), vigor(before).value()),
                difference(forca(asOf).overall(), forca(before).overall()),
                difference(resistencia(asOf).vo2max(), resistencia(before).vo2max()));
    }

    private static OptionalDouble difference(OptionalDouble now, OptionalDouble before) {
        return now.isPresent() && before.isPresent()
                ? OptionalDouble.of(now.getAsDouble() - before.getAsDouble())
                : OptionalDouble.empty();
    }

    /** The value of each attribute at the end of each of the last 12 months, the current one ending {@code today}. */
    public MonthlySeries monthlySeries(LocalDate today) {
        List<OptionalDouble> vigor = new ArrayList<>();
        List<OptionalDouble> forca = new ArrayList<>();
        List<OptionalDouble> resistencia = new ArrayList<>();
        for (int back = MONTHS - 1; back >= 0; back--) {
            LocalDate end = YearMonth.from(today).minusMonths(back).atEndOfMonth();
            LocalDate day = end.isAfter(today) ? today : end;
            vigor.add(vigor(day).value());
            forca.add(forca(day).overall());
            resistencia.add(resistencia(day).vo2max());
        }
        return new MonthlySeries(vigor, forca, resistencia);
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
