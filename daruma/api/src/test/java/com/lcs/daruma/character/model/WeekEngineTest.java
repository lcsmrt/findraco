package com.lcs.daruma.character.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class WeekEngineTest {

    private static final Rules RULES = Rules.CURRENT;
    /** Sundays, the first day of a game week: W1 = 2026-11-01, then one per week. */
    private static final LocalDate W1 = LocalDate.parse("2026-11-01");

    private static LocalDate week(int n) {
        return W1.plusWeeks(n - 1L);
    }

    private static SleepNight goodNight(LocalDate day) {
        return NightFixtures.nightAround(day.toString(), "03:00", 480);
    }

    private static SleepNight badNight(LocalDate day) {
        return NightFixtures.nightAround(day.toString(), "06:00", 300);
    }

    private static List<SleepNight> goodNights(LocalDate weekStart, int count) {
        List<SleepNight> nights = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            nights.add(goodNight(weekStart.plusDays(i)));
        }
        return nights;
    }

    private static WorkoutInput session(LocalDate day) {
        return new WorkoutInput("w-" + day, day, "Bulk", 60, 6, List.of(), day.atTime(12, 0));
    }

    private static ReadingInput page(LocalDate day, int pages) {
        return new ReadingInput("r-" + day, day, 1, pages, day.atTime(12, 0));
    }

    private static SettingsHistory defaults() {
        return new SettingsHistory(List.of(), RULES);
    }

    private static WeekEngine engine(
            LocalDate today,
            List<SleepNight> nights,
            List<WorkoutInput> sessions,
            List<ReadingInput> readings,
            List<FolgaInput> folgas,
            SettingsHistory settings) {
        return new WeekEngine(
                today, W1, NightScoring.scoreAll(nights, RULES), sessions, readings, folgas, settings, RULES);
    }

    private static WeekEngine sleepOnly(LocalDate today, List<SleepNight> nights, List<FolgaInput> folgas) {
        return engine(today, nights, List.of(), List.of(), folgas, defaults());
    }

    @Test
    void aDayWithOnePageIsAReadingDayAndADayWithoutReadingIsNot() {
        List<ReadingInput> readings = List.of(page(W1, 1), page(W1.plusDays(2), 40));
        WeekEngine engine = engine(W1.plusDays(5), List.of(), List.of(), readings, List.of(), defaults());

        assertThat(engine.week(Habit.READING, W1).count()).isEqualTo(2);
        assertThat(engine.dayCounts(Habit.READING, W1)).isTrue();
        assertThat(engine.dayCounts(Habit.READING, W1.plusDays(1))).isFalse();
    }

    @Test
    void aWeekIsGoodAtFiveGoodNightsTargetSessionsAndTargetReadingDays() {
        LocalDate today = week(2).plusDays(3);
        WeekEngine four = sleepOnly(today, goodNights(W1, 4), List.of());
        WeekEngine five = sleepOnly(today, goodNights(W1, 5), List.of());
        assertThat(four.week(Habit.SLEEP, W1).good()).isFalse();
        assertThat(five.week(Habit.SLEEP, W1).good()).isTrue();

        List<WorkoutInput> sessions = List.of(session(W1), session(W1.plusDays(2)), session(W1.plusDays(4)));
        assertThat(engine(today, List.of(), sessions.subList(0, 2), List.of(), List.of(), defaults())
                        .week(Habit.TRAINING, W1)
                        .good())
                .isFalse();
        assertThat(engine(today, List.of(), sessions, List.of(), List.of(), defaults())
                        .week(Habit.TRAINING, W1)
                        .good())
                .isTrue();

        List<ReadingInput> readings = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            readings.add(page(W1.plusDays(i), 10));
        }
        assertThat(engine(today, List.of(), List.of(), readings, List.of(), defaults())
                        .week(Habit.READING, W1)
                        .good())
                .isTrue();
        assertThat(engine(today, List.of(), List.of(), readings.subList(0, 4), List.of(), defaults())
                        .week(Habit.READING, W1)
                        .good())
                .isFalse();
    }

    @Test
    void aGoodWeekWithoutAFolgaEarnsOneAndAFourthIsLostAtThreeHeld() {
        List<SleepNight> nights = new ArrayList<>();
        for (int w = 1; w <= 5; w++) {
            nights.addAll(goodNights(week(w), 5));
        }

        WeekEngine afterThree = sleepOnly(week(4), nights, List.of());
        WeekEngine afterFive = sleepOnly(week(6), nights, List.of());

        assertThat(afterThree.balance(Habit.SLEEP)).isEqualTo(3);
        assertThat(afterFive.balance(Habit.SLEEP)).isEqualTo(3);
        assertThat(afterFive.week(Habit.SLEEP, week(5)).folgaEarned()).isEqualTo(1);
    }

    @Test
    void aWeekMadeGoodByAFolgaEarnsNone() {
        List<SleepNight> nights = new ArrayList<>(goodNights(week(1), 5));
        nights.addAll(goodNights(week(2), 4));
        LocalDate saturday = week(2).plusDays(5);
        List<FolgaInput> folgas = List.of(new FolgaInput(Habit.SLEEP, saturday));

        WeekEngine engine = sleepOnly(week(3).plusDays(1), nights, folgas);

        HabitWeek second = engine.week(Habit.SLEEP, week(2));
        assertThat(second.count()).isEqualTo(5);
        assertThat(second.good()).isTrue();
        assertThat(second.fundedFolgaDays()).containsExactly(saturday);
        assertThat(second.folgaEarned()).isZero();
        assertThat(engine.balance(Habit.SLEEP)).isZero();
    }

    @Test
    void aFolgaWithoutBalanceCountsForNothingAndIsReportedUnfunded() {
        LocalDate saturday = week(1).plusDays(5);
        WeekEngine engine =
                sleepOnly(week(2).plusDays(1), goodNights(week(1), 4), List.of(new FolgaInput(Habit.SLEEP, saturday)));

        HabitWeek first = engine.week(Habit.SLEEP, week(1));
        assertThat(first.count()).isEqualTo(4);
        assertThat(first.unfundedFolgaDays()).containsExactly(saturday);
    }

    @Test
    void aSonoFolgaChangesNoOtherHabitAndNotSaudesSleepRule() {
        // W1: 5 good nights earn a Sono folga. W2: 4 recorded nights, 2 good, and a Sono folga making the goal.
        List<SleepNight> nights = new ArrayList<>(goodNights(week(1), 5));
        nights.addAll(goodNights(week(2), 2));
        nights.add(badNight(week(2).plusDays(2)));
        nights.add(badNight(week(2).plusDays(3)));
        List<WorkoutInput> sessions = List.of(session(week(2)));
        List<ReadingInput> readings = List.of(page(week(2), 5));
        LocalDate today = week(3).plusDays(1);
        List<FolgaInput> folga = List.of(new FolgaInput(Habit.SLEEP, week(2).plusDays(5)));

        WeekEngine without = engine(today, nights, sessions, readings, List.of(), defaults());
        WeekEngine with = engine(today, nights, sessions, readings, folga, defaults());

        assertThat(with.week(Habit.SLEEP, week(2)).count()).isEqualTo(3);
        assertThat(with.week(Habit.TRAINING, week(2))).isEqualTo(without.week(Habit.TRAINING, week(2)));
        assertThat(with.week(Habit.READING, week(2))).isEqualTo(without.week(Habit.READING, week(2)));
        // W2 is still a very bad sleep week for Saude (4 recorded, 2 good): the folga lends it nothing there.
        assertThat(with.saude()).isEqualTo(without.saude());
    }

    @Test
    void aSonoFolgaThatMakesTheWeekGoodAddsNoSaude() {
        // W1: 5 good nights earn the folga, no session (Saude stays at its 100 cap). W2: no session again, -6, and 4
        // good nights plus the Sono folga reach the goal of 5; the +3 of a good Sono week needs 5 real good nights.
        List<SleepNight> nights = new ArrayList<>(goodNights(week(1), 5));
        nights.addAll(goodNights(week(2), 4));
        LocalDate today = week(3).plusDays(1);
        List<FolgaInput> folga = List.of(new FolgaInput(Habit.SLEEP, week(2).plusDays(5)));

        WeekEngine without = engine(today, nights, List.of(), List.of(), List.of(), defaults());
        WeekEngine with = engine(today, nights, List.of(), List.of(), folga, defaults());

        assertThat(with.week(Habit.SLEEP, week(2)).good()).isTrue();
        assertThat(without.week(Habit.SLEEP, week(2)).good()).isFalse();
        assertThat(without.saude()).isEqualTo(94.0);
        assertThat(with.saude()).isEqualTo(94.0);
    }

    @Test
    void streaksRecordMilestonesAtTwoFourEightAndTwelveAndRestartAfterAWeekThatIsNotGood() {
        List<SleepNight> nights = new ArrayList<>();
        for (int w = 1; w <= 12; w++) {
            nights.addAll(goodNights(week(w), 5));
        }
        WeekEngine twelve = sleepOnly(week(13), nights, List.of());
        assertThat(twelve.milestones()).extracting(Milestone::goodWeeks).containsExactly(2, 4, 8, 12);
        assertThat(twelve.streak(Habit.SLEEP)).isEqualTo(12);

        List<SleepNight> broken = new ArrayList<>();
        for (int w : new int[] {1, 2, 3, 4, 6, 7}) {
            broken.addAll(goodNights(week(w), 5));
        }
        broken.addAll(goodNights(week(5), 2));
        WeekEngine engine = sleepOnly(week(8), broken, List.of());
        assertThat(engine.milestones())
                .extracting(m -> m.goodWeeks() + "@" + m.weekStart())
                .containsExactly("2@" + week(2), "4@" + week(4), "2@" + week(7));
        assertThat(engine.streak(Habit.SLEEP)).isEqualTo(2);
    }

    @Test
    void streaksRecordTheLongMilestonesAtTwentySixAndFiftyTwoWeeks() {
        List<SleepNight> nights = new ArrayList<>();
        for (int w = 1; w <= 52; w++) {
            nights.addAll(goodNights(week(w), 5));
        }
        WeekEngine engine = sleepOnly(week(53), nights, List.of());

        assertThat(engine.milestones()).extracting(Milestone::goodWeeks).containsExactly(2, 4, 8, 12, 26, 52);
        assertThat(engine.streak(Habit.SLEEP)).isEqualTo(52);
    }

    @Test
    void raisingTheTrainingTargetKeepsEarlierWeeksJudgedByTheOldOne() {
        SettingsInput raised = new SettingsInput(week(2), Instant.parse("2026-11-09T09:00:00Z"), 4, 5, Map.of());
        List<WorkoutInput> sessions = new ArrayList<>();
        for (int w = 1; w <= 2; w++) {
            for (int i = 0; i < 3; i++) {
                sessions.add(session(week(w).plusDays(i)));
            }
        }

        WeekEngine engine = engine(
                week(3).plusDays(1),
                List.of(),
                sessions,
                List.of(),
                List.of(),
                new SettingsHistory(List.of(raised), RULES));

        assertThat(engine.week(Habit.TRAINING, week(1)).target()).isEqualTo(3);
        assertThat(engine.week(Habit.TRAINING, week(1)).good()).isTrue();
        assertThat(engine.week(Habit.TRAINING, week(2)).target()).isEqualTo(4);
        assertThat(engine.week(Habit.TRAINING, week(2)).good()).isFalse();
    }

    @Test
    void saudeMovesMinusEightMinusSixAndPlusThreePerClosedWeek() {
        // W1: 4 recorded nights, 2 good, no workout -> -8. W2: nothing -> second week without a workout -> -6.
        // W3: 5 good nights and 3 sessions -> +3 +3.
        List<SleepNight> nights = new ArrayList<>();
        nights.add(goodNight(week(1)));
        nights.add(goodNight(week(1).plusDays(1)));
        nights.add(badNight(week(1).plusDays(2)));
        nights.add(badNight(week(1).plusDays(3)));
        nights.addAll(goodNights(week(3), 5));
        List<WorkoutInput> sessions =
                List.of(session(week(3)), session(week(3).plusDays(1)), session(week(3).plusDays(2)));

        assertThat(engine(week(2).plusDays(1), nights, List.of(), List.of(), List.of(), defaults())
                        .saude())
                .isCloseTo(92.0, within(1e-9));
        assertThat(engine(week(3).plusDays(1), nights, List.of(), List.of(), List.of(), defaults())
                        .saude())
                .isCloseTo(86.0, within(1e-9));
        assertThat(engine(week(4).plusDays(1), nights, sessions, List.of(), List.of(), defaults())
                        .saude())
                .isCloseTo(92.0, within(1e-9));
    }

    @Test
    void saudeStaysWithinZeroAndOneHundredAndStartsAtOneHundred() {
        List<SleepNight> nights = new ArrayList<>();
        List<WorkoutInput> sessions = new ArrayList<>();
        for (int w = 1; w <= 3; w++) {
            nights.addAll(goodNights(week(w), 5));
            for (int i = 0; i < 3; i++) {
                sessions.add(session(week(w).plusDays(i)));
            }
        }

        assertThat(engine(week(4), nights, sessions, List.of(), List.of(), defaults())
                        .saude())
                .isEqualTo(100.0);
        assertThat(new WeekEngine(W1.plusDays(2), null, Map.of(), List.of(), List.of(), List.of(), defaults(), RULES)
                        .saude())
                .isEqualTo(100.0);
    }

    @Test
    void saudeStopsAtZeroWhenWeeksKeepFallingBelowIt() {
        // Every week: 4 recorded nights, none good (-8), and no workout (-6 from the second week on).
        // 100 - 8 = 92, then -14 a week: 78, 64, 50, 36, 22, 8 after week 7; week 8 would reach -6 and stops at 0.
        List<SleepNight> nights = new ArrayList<>();
        for (int w = 1; w <= 9; w++) {
            for (int i = 0; i < 4; i++) {
                nights.add(badNight(week(w).plusDays(i)));
            }
        }

        assertThat(engine(week(8), nights, List.of(), List.of(), List.of(), defaults())
                        .saude())
                .isEqualTo(8.0);
        assertThat(engine(week(9), nights, List.of(), List.of(), List.of(), defaults())
                        .saude())
                .isEqualTo(0.0);
        assertThat(engine(week(10), nights, List.of(), List.of(), List.of(), defaults())
                        .saude())
                .isEqualTo(0.0);
    }

    @Test
    void folgaRefusalsFollowTheRulesInOrder() {
        List<SleepNight> nights = new ArrayList<>(goodNights(week(1), 5));
        LocalDate weekStart = week(2);
        WeekEngine onFirstDay = sleepOnly(weekStart, nights, List.of());
        WeekEngine midweek = sleepOnly(weekStart.plusDays(2), nights, List.of());
        WeekEngine broke = sleepOnly(weekStart.plusDays(2), goodNights(week(1), 4), List.of());

        assertThat(broke.folgaRefusal(Habit.SLEEP, weekStart).orElseThrow().message())
                .isEqualTo("Sem folga de sono disponível.");
        assertThat(midweek.folgaRefusal(Habit.SLEEP, week(1).plusDays(5))
                        .orElseThrow()
                        .message())
                .isEqualTo("Folga só vale para esta semana (ou a anterior, até domingo).");
        assertThat(midweek.folgaRefusal(Habit.SLEEP, weekStart.plusDays(7))
                        .orElseThrow()
                        .message())
                .isEqualTo("Folga só vale para esta semana (ou a anterior, até domingo).");
        assertThat(onFirstDay.folgaRefusal(Habit.SLEEP, week(1).plusDays(5))).isEmpty();
        assertThat(midweek.folgaRefusal(Habit.SLEEP, weekStart.plusDays(1))).isEmpty();
        assertThat(onFirstDay.folgaRefusal(Habit.SLEEP, week(1)).orElseThrow().message())
                .isEqualTo("Esse dia já conta para a meta.");
        assertThat(DayOfWeek.from(weekStart)).isEqualTo(DayOfWeek.SUNDAY);
    }

    @Test
    void aWeekRunsFromSundayToSaturday() {
        LocalDate friday = LocalDate.parse("2026-12-11");

        assertThat(WeekEngine.weekStartOf(friday, RULES)).isEqualTo(LocalDate.parse("2026-12-06"));
        assertThat(WeekEngine.weekStartOf(LocalDate.parse("2026-12-06"), RULES))
                .isEqualTo(LocalDate.parse("2026-12-06"));
        assertThat(WeekEngine.weekStartOf(LocalDate.parse("2026-12-12"), RULES))
                .isEqualTo(LocalDate.parse("2026-12-06"));
        assertThat(WeekEngine.weekStartOf(LocalDate.parse("2026-12-13"), RULES))
                .isEqualTo(LocalDate.parse("2026-12-13"));
        assertThat(WeekEngine.weekStartOf(friday, RULES).getDayOfWeek()).isEqualTo(DayOfWeek.SUNDAY);
    }

    @Test
    void pastRecordsRegroupIntoSundayWeeks() {
        LocalDate sunday = LocalDate.parse("2026-11-29");
        LocalDate saturday = LocalDate.parse("2026-12-05");
        List<WorkoutInput> sessions = List.of(session(sunday), session(saturday));

        WeekEngine engine =
                engine(LocalDate.parse("2026-12-08"), List.of(), sessions, List.of(), List.of(), defaults());

        assertThat(engine.week(Habit.TRAINING, sunday).count()).isEqualTo(2);
        assertThat(engine.week(Habit.TRAINING, saturday.plusDays(1)).count()).isZero();
    }
}
