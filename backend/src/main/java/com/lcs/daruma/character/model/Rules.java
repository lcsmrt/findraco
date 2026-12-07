package com.lcs.daruma.character.model;

import java.time.LocalTime;
import java.util.List;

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
        Attributes attributes) {

    public static final Rules CURRENT = new Rules(
            3,
            new Sleep(420, 540, LocalTime.of(2, 0), LocalTime.of(4, 0), 7, 3, 86, 2, 30, 960),
            new Energia(450, 8, 8, 14, 5, 4),
            new Fadiga(15, 0.70, 0.78, 0.85, 0.75, 0.05, 360, 0.5),
            new Visibility(40, 5, 50),
            new Saude(100, -8, 4, 2, -6, 3),
            new Conditions(7, 4, 2, 5, 360, 2, 70, 10, 14, 50, 3, 6, 7, 2),
            new Rendimento(70, 40, 50, 70, 0.85, 0.7, 0.9, 1.1, 1.1),
            new Weeks(5, 3, 5, 3, List.of(2, 4, 8, 12, 26, 52)),
            new Attributes(
                    90,
                    7,
                    List.of(35.0, 55.0, 75.0, 90.0),
                    12,
                    60,
                    3,
                    0.015,
                    0.75,
                    40,
                    0.01,
                    2,
                    0.015,
                    0.80,
                    504.9,
                    44.73,
                    120));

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
            List<Double> vigorTiers,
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
}
