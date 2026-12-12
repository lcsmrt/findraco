package com.lcs.daruma.character.model;

import com.lcs.daruma.profile.model.Sex;
import com.lcs.daruma.training.model.Exercise;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * The game's rules, global and versioned: they change for balance and realism, never per player. A change of any
 * value ships with a new {@code version}, and every status and attribute is recomputed from the facts under the rules
 * in force (the golden test fails on a change without a bump).
 */
public record Rules(
        int version,
        Sleep sleep,
        Energia energia,
        Fadiga fadiga,
        Visibility visibility,
        Saude saude,
        Conditions conditions,
        Rendimento rendimento,
        Weeks weeks,
        Attributes attributes,
        Standards standards,
        Progression progression,
        Levels levels,
        Maturity maturity,
        Questions questions,
        Week week,
        Agenda agenda) {

    public static final Rules CURRENT = new Rules(
            9,
            new Sleep(420, 540, LocalTime.of(2, 0), LocalTime.of(4, 0), 7, 3, 86, 2, 30, 960),
            new Energia(450, 8, 8, 14, 5, 4),
            new Fadiga(15, 0.70, 0.78, 0.85, 0.75, 0.05, 360, 0.5),
            new Visibility(40, 5, 50),
            new Saude(100, -8, 4, 2, -6, 3),
            new Conditions(7, 4, 2, 5, 360, 2, 70, 10, 14, 50, 3, 6, 7, 2),
            new Rendimento(70, 40, 50, 70, 0.85, 0.7, 0.9, 1.1, 1.1),
            new Weeks(5, 3, 5, 3, List.of(2, 4, 8, 12, 26, 52)),
            new Attributes(90, 7, 10, 60, 3, 0.015, 0.75, 40, 0.01, 2, 0.015, 0.80, 504.9, 44.73, 120),
            new Standards(
                    Map.of(
                            Exercise.AGACHAMENTO_LIVRE,
                            Map.of(
                                    Sex.M, List.of(0.75, 1.25, 1.50, 2.25, 2.75),
                                    Sex.F, List.of(0.50, 0.75, 1.25, 1.50, 2.00)),
                            Exercise.SUPINO_RETO_BARRA,
                            Map.of(
                                    Sex.M, List.of(0.50, 0.75, 1.25, 1.75, 2.00),
                                    Sex.F, List.of(0.25, 0.50, 0.75, 1.00, 1.50)),
                            Exercise.LEVANTAMENTO_TERRA,
                            Map.of(
                                    Sex.M, List.of(1.00, 1.50, 2.00, 2.50, 3.00),
                                    Sex.F, List.of(0.50, 1.00, 1.25, 1.75, 2.50)),
                            Exercise.DESENVOLVIMENTO_BARRA,
                            Map.of(
                                    Sex.M, List.of(0.40, 0.55, 0.80, 1.05, 1.35),
                                    Sex.F, List.of(0.20, 0.35, 0.50, 0.75, 1.00)),
                            Exercise.REMADA_CURVADA_BARRA,
                            Map.of(
                                    Sex.M, List.of(0.50, 0.75, 1.00, 1.50, 1.75),
                                    Sex.F, List.of(0.30, 0.45, 0.70, 0.95, 1.25)),
                            Exercise.BARRA_FIXA,
                            Map.of(
                                    Sex.M, List.of(0.95, 1.20, 1.45, 1.70, 2.00),
                                    Sex.F, List.of(0.75, 0.95, 1.15, 1.40, 1.65))),
                    Map.of(
                            Sex.M,
                            Map.of(
                                    20, List.of(41.7, 45.4, 51.1, 55.4),
                                    30, List.of(40.5, 44.0, 48.3, 54.0),
                                    40, List.of(38.5, 42.4, 46.4, 52.5),
                                    50, List.of(35.6, 39.2, 43.4, 48.9),
                                    60, List.of(32.3, 35.5, 39.5, 45.7),
                                    70, List.of(29.4, 32.3, 36.7, 42.1)),
                            Sex.F,
                            Map.of(
                                    20, List.of(36.1, 39.5, 43.9, 49.6),
                                    30, List.of(34.4, 37.8, 42.4, 47.4),
                                    40, List.of(33.0, 36.3, 39.7, 45.3),
                                    50, List.of(30.1, 33.0, 36.7, 41.1),
                                    60, List.of(27.5, 30.0, 33.0, 37.8),
                                    70, List.of(25.9, 28.1, 30.9, 36.7)))),
            new Progression(2.5, 1.0),
            new Levels(
                    List.of(0.0, 20.0, 50.0, 65.0, 80.0, 95.0, 99.0, 99.5),
                    List.of(5.0, 20.0, 50.0, 80.0, 95.0),
                    1.5,
                    List.of(40.0, 60.0, 80.0, 95.0),
                    15.0,
                    1.5,
                    365,
                    List.of(0.0, 250.0, 1500.0, 3000.0, 6000.0, 12000.0, 20000.0, 25000.0, 36500.0)),
            new Maturity(
                    Map.of(Habit.SLEEP, 7, Habit.TRAINING, 4, Habit.READING, 7),
                    List.of(0, 10, 30, 66),
                    1,
                    LocalTime.of(4, 0)),
            new Questions(LocalTime.of(18, 0), 14),
            new Week(DayOfWeek.SUNDAY),
            new Agenda(5, 60, 30, LocalTime.of(7, 0), 15, 5, 960));

    /** A night is good with {@code goodPoints}; a sleep is valid between the two bounds, in minutes. */
    public record Sleep(
            int durationFromMinutes,
            int durationToMinutes,
            LocalTime timingFrom,
            LocalTime timingTo,
            int sriWindowNights,
            int sriMinPairs,
            int sriThreshold,
            int goodPoints,
            int minValidMinutes,
            int maxValidMinutes) {}

    public record Energia(
            int needMinutes,
            double perHourOfDebt,
            int olderFromNight,
            int olderToNight,
            double olderThresholdHours,
            double perHourOfOlderDebt) {}

    public record Fadiga(
            double loadDivisor,
            double recoveryGood,
            double recoveryNotGood,
            double recoveryShort,
            double recoveryUnrecorded,
            double restDayBonus,
            int shortNightMinutes,
            double checkinWeight) {}

    public record Visibility(double fadigaShownFrom, int reportedFatigueShownFrom, double estresseShownFrom) {}

    public record Saude(
            double start,
            double veryBadSleepWeek,
            int veryBadMinRecorded,
            int veryBadMaxGood,
            double noWorkoutSecondWeek,
            double goodWeek) {}

    public record Conditions(
            int dorMinEffort,
            int dorMinSets,
            int dorExtraDays,
            int dorExtendSoreness,
            int privadoMinutes,
            int privadoExitGoodNights,
            double sobrecarregadoFadiga,
            int sobrecarregadoDays,
            int sobrecarregadoWindow,
            double sobrecarregadoExitBelow,
            int sobrecarregadoExitDays,
            int descansadoGoodNights,
            int descansadoWindow,
            int descansadoGraceDays) {}

    public record Rendimento(
            double energiaHighFrom,
            double energiaMidFrom,
            double fadigaMidFrom,
            double fadigaLowFrom,
            double midBand,
            double lowBand,
            double privado,
            double descansado,
            double cap) {}

    public record Weeks(
            int sleepGoodNights, int defaultTraining, int defaultReading, int folgaCap, List<Integer> milestones) {}

    public record Attributes(
            int vigorDays,
            int vigorMinNights,
            int epleyMaxReps,
            int e1rmWindowDays,
            int forcaGraceWeeks,
            double forcaDecayPerWeek,
            double forcaFloor,
            int ageFactorFromYears,
            double ageFactorPerYear,
            int resistenciaGraceWeeks,
            double resistenciaDecayPerWeek,
            double resistenciaFloor,
            double cooperOffset,
            double cooperDivisor,
            int staleVo2maxDays) {}

    /**
     * The one ladder: tier starts on the 0-100 position, and the rulers that turn each measure into a position.
     * Provisional numbers; a change ships with a new rules version.
     */
    public record Levels(
            List<Double> tierStarts,
            List<Double> strengthPercentiles,
            double strengthTopFactor,
            List<Double> vo2Percentiles,
            double vo2FloorMlKgMin,
            double vo2TopFactor,
            int sabedoriaDays,
            List<Double> sabedoriaPages) {}

    /**
     * Habit maturity: the weekly opportunities each habit is judged against, where each stage starts (Novo, Em
     * formação, Estável, Consolidado), and how late a fact may be first recorded and still earn its point: by the end of
     * the game day {@code onTimeDaysAfter} days after its own, the game day rolling over at {@code dayRollover}.
     */
    public record Maturity(
            Map<Habit, Integer> referencePerWeek,
            List<Integer> stageStarts,
            int onTimeDaysAfter,
            LocalTime dayRollover) {}

    /**
     * Daily questions: today's workout and reading are asked from {@code eveningFrom} (until the game day rolls over),
     * and a book is in progress with a reading in the last {@code inProgressDays} days and pages left.
     */
    public record Questions(LocalTime eveningFrom, int inProgressDays) {}

    /** The first day of the game week; the week runs from it through the day before its next occurrence. */
    public record Week(DayOfWeek start) {}

    /**
     * The agenda: a workout block lasts the mean of the routine's last {@code historySessions} sessions (rounded to 5
     * minutes), or {@code defaultWorkoutMinutes} with none; a reading block {@code defaultReadingMinutes}; a day
     * without a wake target wakes at {@code defaultWake}; an activity starts on a {@code minuteStep} and lasts
     * {@code minDuration} to {@code maxDuration} minutes. The bedtime is {@code Sleep.durationFromMinutes} before the
     * next wake target.
     */
    public record Agenda(
            int historySessions,
            int defaultWorkoutMinutes,
            int defaultReadingMinutes,
            LocalTime defaultWake,
            int minuteStep,
            int minDuration,
            int maxDuration) {}

    /** The smallest raise of the next load: barbell, machine and cable; per dumbbell. */
    public record Progression(double stepKg, double dumbbellStepKg) {}

    /**
     * External rulers. Strength: bodyweight multiples of the estimated 1RM at which each tier (Iniciante to Elite) is
     * reached, per ruler lift and sex (Strength Level); barra fixa counts bodyweight plus the added load, its ruler
     * derived from Strength Level's added-weight table at 70 kg (male) and 60 kg (female). Endurance: Cooper Institute VO2max (ml/kg/min) at the 40th, 60th, 80th and
     * 95th percentile (Regular, Bom, Excelente, Superior) per sex and age band.
     */
    public record Standards(
            Map<Exercise, Map<Sex, List<Double>>> strength, Map<Sex, Map<Integer, List<Double>>> vo2max) {}
}
