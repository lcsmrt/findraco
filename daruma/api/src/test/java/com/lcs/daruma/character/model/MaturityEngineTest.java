package com.lcs.daruma.character.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MaturityEngineTest {

    private static final Rules RULES = Rules.CURRENT;

    private static LocalDate d(String day) {
        return LocalDate.parse(day);
    }

    /** A good night of {@code day} first recorded at {@code recorded}. */
    private static SleepNight night(String day, String recorded) {
        SleepNight night = NightFixtures.nightAround(day, "03:00", 480);
        return new SleepNight(
                night.night(),
                night.sleptAt(),
                night.wokeAt(),
                night.wakeFeeling(),
                night.zone(),
                LocalDateTime.parse(recorded));
    }

    /** A good night recorded the next noon: on time. */
    private static SleepNight night(String day) {
        return night(day, d(day).plusDays(1).atTime(12, 0).toString());
    }

    private static WorkoutInput session(String day, String recorded) {
        return new WorkoutInput("w-" + day, d(day), "Bulk", 60, 6, List.of(), LocalDateTime.parse(recorded));
    }

    private static WorkoutInput session(String day) {
        return session(day, d(day).atTime(20, 0).toString());
    }

    private static ReadingInput pages(String day, int pages, String recorded) {
        return new ReadingInput("r-" + day, d(day), 1, pages, LocalDateTime.parse(recorded));
    }

    private static MaturityEngine engine(
            String today,
            List<SleepNight> nights,
            List<WorkoutInput> sessions,
            List<ReadingInput> readings,
            List<FolgaInput> folgas,
            Rules rules) {
        List<LocalDate> days = new ArrayList<>();
        nights.forEach(n -> days.add(n.night()));
        sessions.forEach(s -> days.add(s.day()));
        readings.forEach(r -> days.add(r.day()));
        folgas.forEach(f -> days.add(f.day()));
        LocalDate first = days.stream().min(LocalDate::compareTo).orElse(null);
        Map<LocalDate, NightScore> scored = NightScoring.scoreAll(nights, rules);
        WeekEngine weeks = new WeekEngine(
                d(today), first, scored, sessions, readings, folgas, new SettingsHistory(List.of(), rules), rules);
        return new MaturityEngine(d(today), scored, sessions, readings, weeks, rules);
    }

    private static MaturityEngine training(String today, WorkoutInput... sessions) {
        return engine(today, List.of(), List.of(sessions), List.of(), List.of(), RULES);
    }

    private static int score(MaturityEngine engine, Habit habit) {
        return engine.maturity(habit).score();
    }

    @Test
    void aHabitWithoutFactsIsNovoAtZero() {
        MaturityEngine engine = engine("2026-12-08", List.of(), List.of(), List.of(), List.of(), RULES);

        for (Habit habit : Habit.values()) {
            HabitMaturity maturity = engine.maturity(habit);

            assertThat(maturity.score()).isZero();
            assertThat(maturity.stage()).isEqualTo(MaturityStage.NOVO);
            assertThat(maturity.pointsToNext()).isEqualTo(10);
            assertThat(maturity.next()).isEqualTo(MaturityStage.EM_FORMACAO);
        }
    }

    @Test
    void anOnTimeRepetitionAddsOnePoint() {
        MaturityEngine engine = training("2026-12-02", session("2026-12-01"), session("2026-12-02"));

        assertThat(score(engine, Habit.TRAINING)).isEqualTo(2);
    }

    @Test
    void aRepetitionRecordedAfterTheNextGameDayAddsNothing() {
        MaturityEngine onTime = engine(
                "2026-12-02", List.of(night("2026-11-30", "2026-12-02T03:59")), List.of(), List.of(), List.of(), RULES);
        MaturityEngine late = engine(
                "2026-12-02", List.of(night("2026-11-30", "2026-12-02T04:00")), List.of(), List.of(), List.of(), RULES);

        assertThat(score(onTime, Habit.SLEEP)).isEqualTo(1);
        assertThat(score(late, Habit.SLEEP)).isZero();
    }

    @Test
    void aClosedWeekSubtractsTheMissedReferenceOpportunities() {
        MaturityEngine treino = training(
                "2026-12-08",
                session("2026-11-30"),
                session("2026-12-01"),
                session("2026-12-02"),
                session("2026-12-03", "2026-12-05T10:00"));
        List<SleepNight> nights = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            nights.add(night(d("2026-11-23").plusDays(i).toString()));
        }
        for (String day : List.of("2026-11-30", "2026-12-01", "2026-12-02", "2026-12-03", "2026-12-05")) {
            nights.add(night(day));
        }
        MaturityEngine sono = engine(
                "2026-12-08",
                nights,
                List.of(),
                List.of(),
                List.of(new FolgaInput(Habit.SLEEP, d("2026-12-04"))),
                RULES);

        HabitMaturity maturity = treino.maturity(Habit.TRAINING);

        assertThat(maturity.score()).isEqualTo(2);
        assertThat(maturity.stage()).isEqualTo(MaturityStage.NOVO);
        assertThat(maturity.pointsToNext()).isEqualTo(8);
        // 7 on the first week, then 5 good nights - (7 - 5 - 1 folga) = 4.
        assertThat(score(sono, Habit.SLEEP)).isEqualTo(11);
    }

    @Test
    void theScoreNeverGoesBelowZero() {
        MaturityEngine engine =
                training("2026-12-14", session("2026-11-30"), session("2026-12-01"), session("2026-12-02"));

        assertThat(score(engine, Habit.TRAINING)).isZero();
    }

    @Test
    void stagesFollowTheBounds() {
        List<Integer> starts = RULES.maturity().stageStarts();

        HabitMaturity nine = HabitMaturity.of(Habit.READING, 9, starts);
        HabitMaturity ten = HabitMaturity.of(Habit.READING, 10, starts);
        HabitMaturity twentyNine = HabitMaturity.of(Habit.READING, 29, starts);
        HabitMaturity thirty = HabitMaturity.of(Habit.READING, 30, starts);
        HabitMaturity sixtyFive = HabitMaturity.of(Habit.READING, 65, starts);
        HabitMaturity sixtySix = HabitMaturity.of(Habit.READING, 66, starts);

        assertThat(nine.stage()).isEqualTo(MaturityStage.NOVO);
        assertThat(nine.pointsToNext()).isEqualTo(1);
        assertThat(ten.stage()).isEqualTo(MaturityStage.EM_FORMACAO);
        assertThat(twentyNine.stage()).isEqualTo(MaturityStage.EM_FORMACAO);
        assertThat(twentyNine.pointsToNext()).isEqualTo(1);
        assertThat(thirty.stage()).isEqualTo(MaturityStage.ESTAVEL);
        assertThat(sixtyFive.stage()).isEqualTo(MaturityStage.ESTAVEL);
        assertThat(sixtyFive.pointsToNext()).isEqualTo(1);
        assertThat(sixtySix.stage()).isEqualTo(MaturityStage.CONSOLIDADO);
        assertThat(sixtySix.pointsToNext()).isNull();
        assertThat(sixtySix.next()).isNull();
    }

    @Test
    void habitsOutsideTheFociKeepScoring() {
        // No focus exists for the engine: reading and training both score on their own.
        MaturityEngine engine = engine(
                "2026-12-02",
                List.of(),
                List.of(session("2026-12-01")),
                List.of(pages("2026-12-01", 12, "2026-12-01T21:00"), pages("2026-12-02", 0, "2026-12-02T21:00")),
                List.of(),
                RULES);

        assertThat(score(engine, Habit.TRAINING)).isEqualTo(1);
        assertThat(score(engine, Habit.READING)).isEqualTo(1);
    }

    @Test
    void anOpenWeekCountsItsRepetitionsWithoutSubtracting() {
        List<WorkoutInput> sessions = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            sessions.add(session(d("2026-11-16").plusDays(i).toString()));
        }
        for (int i = 0; i < 4; i++) {
            sessions.add(session(d("2026-11-23").plusDays(i).toString()));
        }
        sessions.add(session("2026-11-30"));
        sessions.add(session("2026-12-01"));
        // Week of 11-30 is still open on 12-02: ten from the closed weeks, two on time so far.
        MaturityEngine engine = engine("2026-12-02", List.of(), sessions, List.of(), List.of(), RULES);

        HabitMaturity maturity = engine.maturity(Habit.TRAINING);

        assertThat(maturity.score()).isEqualTo(12);
        assertThat(maturity.stage()).isEqualTo(MaturityStage.EM_FORMACAO);
    }

    @Test
    void scoresFollowTheReferenceInTheRules() {
        List<WorkoutInput> sessions = List.of(session("2026-11-30"), session("2026-12-01"), session("2026-12-02"));
        Rules.Maturity stricter = new Rules.Maturity(
                Map.of(Habit.SLEEP, 7, Habit.TRAINING, 5, Habit.READING, 7),
                RULES.maturity().stageStarts(),
                1,
                RULES.maturity().dayRollover());

        MaturityEngine current = engine("2026-12-08", List.of(), sessions, List.of(), List.of(), RULES);
        MaturityEngine changed =
                engine("2026-12-08", List.of(), sessions, List.of(), List.of(), withMaturity(stricter));

        assertThat(score(current, Habit.TRAINING)).isEqualTo(2);
        assertThat(score(changed, Habit.TRAINING)).isEqualTo(1);
    }

    static Rules withMaturity(Rules.Maturity maturity) {
        return new Rules(
                RULES.version(),
                RULES.sleep(),
                RULES.energia(),
                RULES.fadiga(),
                RULES.visibility(),
                RULES.saude(),
                RULES.conditions(),
                RULES.rendimento(),
                RULES.weeks(),
                RULES.attributes(),
                RULES.standards(),
                RULES.progression(),
                RULES.levels(),
                maturity,
                RULES.questions(),
                RULES.week(),
                RULES.agenda());
    }
}
