package com.lcs.daruma.character.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class StatusEngineTest {

    private static final Rules RULES = Rules.CURRENT;
    private static final LocalDate TODAY = LocalDate.parse("2026-12-08");

    /** A night starting on {@code daysBeforeToday} days before today and lasting {@code hours} from 23:00. */
    private static SleepNight nightOf(int daysBeforeToday, double hours) {
        LocalDate date = TODAY.minusDays(daysBeforeToday);
        long minutes = Math.round(hours * 60);
        return NightFixtures.nightAround(date.toString(), "03:00", (int) minutes);
    }

    private static Map<LocalDate, NightScore> scored(SleepNight... nights) {
        return NightScoring.scoreAll(List.of(nights), RULES);
    }

    private static Map<LocalDate, NightScore> sevenNights(double hours) {
        List<SleepNight> nights = new ArrayList<>();
        for (int back = 1; back <= 7; back++) {
            nights.add(nightOf(back, hours));
        }
        return NightScoring.scoreAll(nights, RULES);
    }

    private static CheckinInput checkin(LocalDate day, int quality, int stress, int fatigue, int soreness) {
        return new CheckinInput(day, quality, stress, fatigue, soreness);
    }

    private static WorkoutInput session(LocalDate day, int minutes, int effort) {
        return new WorkoutInput("s-" + day, day, "Bulk", minutes, effort, List.of(), day.atTime(12, 0));
    }

    private static Status status(
            Map<LocalDate, NightScore> nights, List<CheckinInput> checkins, List<WorkoutInput> sessions) {
        return StatusEngine.compute(TODAY, nights, checkins, sessions, RULES);
    }

    @Test
    void sessionLoadIsEffortTimesMinutes() {
        assertThat(session(TODAY, 60, 8).load()).isEqualTo(480);
    }

    @Test
    void sevenSixHourNightsGiveEnergiaSixteenAndAnEightHourNightRaisesItToTwentyEight() {
        assertThat(status(sevenNights(6), List.of(), List.of())
                        .energia()
                        .value()
                        .getAsDouble())
                .isCloseTo(16.0, within(1e-9));

        List<SleepNight> nights = new ArrayList<>();
        nights.add(nightOf(1, 8));
        for (int back = 2; back <= 7; back++) {
            nights.add(nightOf(back, 6));
        }
        assertThat(status(NightScoring.scoreAll(nights, RULES), List.of(), List.of())
                        .energia()
                        .value()
                        .getAsDouble())
                .isCloseTo(28.0, within(1e-9));
    }

    @Test
    void anOlderDebtAboveFiveHoursLowersEnergiaByFourPerHourBeyond() {
        // Nights 8..14 back: seven of 6 h = 10.5 h of debt -> (10.5 - 5) * 4 = 22 less; the last 7 are 7 h 30 (no
        // debt).
        List<SleepNight> nights = new ArrayList<>();
        for (int back = 1; back <= 7; back++) {
            nights.add(nightOf(back, 7.5));
        }
        for (int back = 8; back <= 14; back++) {
            nights.add(nightOf(back, 6));
        }

        assertThat(status(NightScoring.scoreAll(nights, RULES), List.of(), List.of())
                        .energia()
                        .value()
                        .getAsDouble())
                .isCloseTo(78.0, within(1e-9));
    }

    /** The nights listed as (days before today, hours), scored together. */
    private static Map<LocalDate, NightScore> nightsAt(double[]... daysAndHours) {
        List<SleepNight> nights = new ArrayList<>();
        for (double[] night : daysAndHours) {
            nights.add(nightOf((int) night[0], night[1]));
        }
        return NightScoring.scoreAll(nights, RULES);
    }

    private static EnergiaState energiaOf(Map<LocalDate, NightScore> nights) {
        return StatusEngine.compute(TODAY, nights, List.of(), List.of(), RULES).energia();
    }

    @Test
    void unrecordedNightCountsTheWindowMeanFromTheFirstRecord() {
        // Three nights of 7 h 30 and one of 7 h 15 from the first record on, then three unrecorded nights: the mean
        // debt is 0.25 / 4 = 0.0625 h, so 0.25 + 3 x 0.0625 = 0.4375 h -> 100 - 8 x 0.4375 = 96.5.
        EnergiaState withMean = energiaOf(
                nightsAt(new double[] {7, 7.5}, new double[] {6, 7.5}, new double[] {5, 7.5}, new double[] {4, 7.25}));
        // The same nights without the 7 h 15 record: the mean is 0, nothing is counted.
        EnergiaState perfect = energiaOf(nightsAt(new double[] {7, 7.5}, new double[] {6, 7.5}, new double[] {5, 7.5}));

        assertThat(withMean.value().getAsDouble()).isCloseTo(96.5, within(1e-9));
        assertThat(withMean.imputedNights()).isEqualTo(3);
        assertThat(perfect.value().getAsDouble()).isCloseTo(100.0, within(1e-9));
        assertThat(perfect.imputedNights()).isZero();
    }

    @Test
    void nightsBeforeTheFirstRecordAddNoDebt() {
        // Records on the nights 1 and 3 days back (6 h, debt 1.5 h each) leave night 2 unrecorded after the first
        // record: it costs the mean 1.5 h. The 11 nights before the first record cost nothing.
        EnergiaState energia = energiaOf(nightsAt(new double[] {3, 6}, new double[] {1, 6}));

        assertThat(energia.debtLast7Hours()).isCloseTo(4.5, within(1e-9));
        assertThat(energia.debtOlderHours()).isZero();
        assertThat(energia.imputedNights()).isEqualTo(1);
        assertThat(energia.value().getAsDouble()).isCloseTo(64.0, within(1e-9));
    }

    @Test
    void noRecordInTheLastSevenIsSemDados() {
        // Eight to ten days back there are records, the last seven nights hold none.
        EnergiaState energia = energiaOf(nightsAt(new double[] {9, 6}, new double[] {10, 6}, new double[] {11, 6}));

        assertThat(energia.value()).isEmpty();
        assertThat(energia.band()).isEqualTo(EnergiaBand.SEM_DADOS);
        assertThat(energia.imputedNights()).isZero();
    }

    @Test
    void recordingANightNoWorseThanTheMeanNeverLowersEnergia() {
        // Debts 1.5, 0.5, 1.0 and 0 h (mean 0.75 h) with the nights 7, 5, 3 and 1 days back unrecorded.
        Map<LocalDate, NightScore> base =
                nightsAt(new double[] {8, 6}, new double[] {6, 7}, new double[] {4, 6.5}, new double[] {2, 7.5});
        double before = energiaOf(base).value().getAsDouble();

        // A 7 h night (0.5 h) is better than the mean: Energia rises.
        Map<LocalDate, NightScore> better = nightsAt(
                new double[] {8, 6}, new double[] {6, 7}, new double[] {4, 6.5}, new double[] {2, 7.5}, new double[] {
                    5, 7
                });
        // A 6 h 45 night (0.75 h) is exactly the mean: Energia does not fall.
        Map<LocalDate, NightScore> atTheMean = nightsAt(
                new double[] {8, 6}, new double[] {6, 7}, new double[] {4, 6.5}, new double[] {2, 7.5}, new double[] {
                    5, 6.75
                });
        // A 5 h night (2.5 h) is worse than the mean: Energia falls.
        Map<LocalDate, NightScore> worse = nightsAt(
                new double[] {8, 6}, new double[] {6, 7}, new double[] {4, 6.5}, new double[] {2, 7.5}, new double[] {
                    5, 5
                });

        assertThat(energiaOf(better).value().getAsDouble()).isGreaterThanOrEqualTo(before);
        assertThat(energiaOf(atTheMean).value().getAsDouble()).isGreaterThanOrEqualTo(before - 1e-9);
        assertThat(energiaOf(worse).value().getAsDouble()).isLessThan(before);
    }

    @Test
    void energiaIsSemDadosWithoutAV1NightAmongTheLastSeven() {
        Status status = status(scored(nightOf(9, 8)), List.of(), List.of());

        assertThat(status.energia().value()).isEmpty();
        assertThat(status.energia().band()).isEqualTo(EnergiaBand.SEM_DADOS);
    }

    @Test
    void energiaIsTheSameWithAndWithoutAnyCheckin() {
        Map<LocalDate, NightScore> nights = sevenNights(6);
        List<CheckinInput> checkins = List.of(checkin(TODAY, 1, 7, 7, 7), checkin(TODAY.minusDays(1), 7, 1, 1, 1));

        assertThat(status(nights, checkins, List.of()).energia().value())
                .isEqualTo(status(nights, List.of(), List.of()).energia().value());
    }

    @Test
    void divergenceNoticeForGoodReportOnLowSleepOrBadReportOnGoodSleep() {
        String notice = "Seu relato diverge do sono registrado; a Energia segue o sono medido.";
        Map<LocalDate, NightScore> rested = sevenNights(8); // Energia 100
        Map<LocalDate, NightScore> worn = sevenNights(6); // Energia 16

        assertThat(status(rested, List.of(checkin(TODAY, 6, 4, 4, 4)), List.of())
                        .notice())
                .contains(notice);
        assertThat(status(worn, List.of(checkin(TODAY, 2, 4, 4, 4)), List.of()).notice())
                .contains(notice);
        assertThat(status(rested, List.of(checkin(TODAY, 4, 4, 4, 4)), List.of())
                        .notice())
                .isEmpty();
        assertThat(status(rested, List.of(checkin(TODAY, 5, 4, 4, 4)), List.of())
                        .notice())
                .isEmpty();
    }

    @Test
    void fadigaFollowsYesterdayTimesTheNightsRecoveryFactorAndTheRestDayBonus() {
        // Day 1 (D-3): session 8 x 60 = 480 -> 32. Night of D-3 is good (8 h, midpoint 03:00): D-2 = 32 x 0.70 = 22.4
        // (D-3 had a session, no bonus). D-1 = 22.4 x (0.70 - 0.05 after the rest day D-2) = 14.56.
        LocalDate dayOne = TODAY.minusDays(3);
        Map<LocalDate, NightScore> nights = scored(nightOf(3, 8), nightOf(2, 8), nightOf(1, 8));

        FadigaSeries series =
                status(nights, List.of(), List.of(session(dayOne, 60, 8))).fadigaSeries();

        assertThat(series.on(dayOne)).isCloseTo(32.0, within(1e-9));
        assertThat(series.on(TODAY.minusDays(2))).isCloseTo(22.4, within(1e-9));
        assertThat(series.on(TODAY.minusDays(1))).isCloseTo(14.56, within(1e-9));
    }

    @Test
    void recoveryFactorsForNotGoodLongNightShortNightAndUnrecordedNight() {
        LocalDate dayOne = TODAY.minusDays(1);
        List<WorkoutInput> sessions = List.of(session(dayOne, 100, 9)); // 900 / 15 = 60

        // Night of D-1: 7 h 20 with a late midpoint (not good, >= 6 h) -> 0.78
        SleepNight notGood = NightFixtures.nightAround(dayOne.toString(), "06:00", 440);
        assertThat(status(scored(notGood), List.of(), sessions).fadigaSeries().on(TODAY))
                .isCloseTo(60 * 0.78, within(1e-9));
        // Under 6 h -> 0.85
        SleepNight shortNight = NightFixtures.nightAround(dayOne.toString(), "06:00", 300);
        assertThat(status(scored(shortNight), List.of(), sessions)
                        .fadigaSeries()
                        .on(TODAY))
                .isCloseTo(60 * 0.85, within(1e-9));
        // Unrecorded -> 0.75
        assertThat(status(Map.of(), List.of(), sessions).fadigaSeries().on(TODAY))
                .isCloseTo(60 * 0.75, within(1e-9));
    }

    @Test
    void aCheckinAveragesFadigaWithTheReportedValueBeforeTheDaysSessionsAndTheNextDayContinues() {
        LocalDate dayOne = TODAY.minusDays(1);
        Map<LocalDate, NightScore> nights = scored(nightOf(1, 8));
        // D-1: session 100 -> 60. Today: model 60 x 0.70 = 42; reported 6 -> 83.33; mean 62.67.
        List<WorkoutInput> sessions = List.of(session(dayOne, 100, 9));

        FadigaSeries series =
                status(nights, List.of(checkin(TODAY, 4, 4, 6, 4)), sessions).fadigaSeries();

        assertThat(series.beforeOn(TODAY)).isCloseTo((42 + 100.0 * 5 / 6) / 2, within(1e-9));
        assertThat(series.on(TODAY)).isCloseTo((42 + 100.0 * 5 / 6) / 2, within(1e-9));
        // A session the same day adds its load after the average.
        List<WorkoutInput> withToday = List.of(session(dayOne, 100, 9), session(TODAY, 30, 6));
        assertThat(status(nights, List.of(checkin(TODAY, 4, 4, 6, 4)), withToday)
                        .fadigaSeries()
                        .on(TODAY))
                .isCloseTo((42 + 100.0 * 5 / 6) / 2 + 12, within(1e-9));
    }

    @Test
    void estresseIsTheMeanOfTheLastThreeDaysAndNoneWithoutACheckin() {
        assertThat(status(Map.of(), List.of(), List.of()).estresse()).isEmpty();

        List<CheckinInput> checkins = List.of(
                checkin(TODAY, 4, 7, 4, 4), // 100
                checkin(TODAY.minusDays(2), 4, 4, 4, 4), // 50
                checkin(TODAY.minusDays(3), 4, 1, 4, 4)); // outside the window
        assertThat(status(Map.of(), checkins, List.of()).estresse().getAsDouble())
                .isCloseTo(75.0, within(1e-9));
    }

    @Test
    void fadigaIsShownFromFortyOrReportedFiveAndEstresseFromFifty() {
        // 585 load points give 39, 600 give 40.
        assertThat(status(Map.of(), List.of(), List.of(session(TODAY, 65, 9))).fadigaShown())
                .isFalse(); // 39
        assertThat(status(Map.of(), List.of(), List.of(session(TODAY, 60, 10))).fadigaShown())
                .isTrue(); // 40
        assertThat(status(Map.of(), List.of(checkin(TODAY, 4, 4, 5, 4)), List.of())
                        .fadigaShown())
                .isTrue(); // reported 5 even though the value is 33
        assertThat(status(Map.of(), List.of(checkin(TODAY, 4, 4, 4, 4)), List.of())
                        .fadigaShown())
                .isFalse();
        // Estresse: rating 4 maps to exactly 50 (shown), rating 3 to 33 (hidden).
        assertThat(status(Map.of(), List.of(checkin(TODAY, 4, 4, 4, 4)), List.of())
                        .estresseShown())
                .isTrue();
        assertThat(status(Map.of(), List.of(checkin(TODAY, 4, 3, 4, 4)), List.of())
                        .estresseShown())
                .isFalse();
    }

    @Test
    void rendimentoMultipliesTheBandsAndCapsAtOneHundredTen() {
        EnergiaState high = StatusEngine.energia(TODAY.minusDays(1), sevenNightsMap(8), RULES);
        EnergiaState mid = StatusEngine.energia(TODAY.minusDays(1), sevenNightsMap(6.9), RULES); // debt 4.2 h -> 66.4
        EnergiaState low = StatusEngine.energia(TODAY.minusDays(1), sevenNightsMap(6), RULES);
        EnergiaState none = StatusEngine.energia(TODAY.minusDays(1), Map.of(), RULES);

        assertThat(StatusEngine.rendimento(high, 10, false, false, RULES)).isCloseTo(1.0, within(1e-9));
        assertThat(StatusEngine.rendimento(none, 10, false, false, RULES)).isCloseTo(1.0, within(1e-9));
        assertThat(StatusEngine.rendimento(mid, 60, false, false, RULES)).isCloseTo(0.85 * 0.85, within(1e-9));
        assertThat(StatusEngine.rendimento(low, 70, false, false, RULES)).isCloseTo(0.7 * 0.7, within(1e-9));
        assertThat(StatusEngine.rendimento(high, 10, true, false, RULES)).isCloseTo(0.9, within(1e-9));
        assertThat(StatusEngine.rendimento(high, 10, false, true, RULES)).isCloseTo(1.1, within(1e-9));
        assertThat(StatusEngine.rendimento(high, 49.9, false, true, RULES)).isCloseTo(1.1, within(1e-9));
        assertThat(StatusEngine.rendimento(high, 50, false, true, RULES)).isCloseTo(0.85 * 1.1, within(1e-9));
        assertThat(StatusEngine.rendimento(high, 0, true, true, RULES)).isCloseTo(0.99, within(1e-9));
    }

    private static Map<LocalDate, NightScore> sevenNightsMap(double hours) {
        return sevenNights(hours);
    }
}
