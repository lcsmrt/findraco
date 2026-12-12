package com.lcs.daruma.character.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.lcs.daruma.profile.model.Sex;
import com.lcs.daruma.training.model.Exercise;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CharacterEngineTest {

    private static final Rules RULES = Rules.CURRENT;
    private static final ProfileInput MAN = new ProfileInput(LocalDate.parse("1996-01-01"), Sex.M);

    /** A Friday, so no week closed inside the last two days unless a test builds one. */
    private static final LocalDate FRIDAY = LocalDate.parse("2026-12-04");

    private static LocalDate d(String date) {
        return LocalDate.parse(date);
    }

    private static SleepNight night(LocalDate day, double hours) {
        return NightFixtures.nightAround(day.toString(), "03:00", (int) Math.round(hours * 60));
    }

    private static List<SleepNight> lastSevenNights(LocalDate today, double hours) {
        List<SleepNight> nights = new ArrayList<>();
        for (int back = 1; back <= 7; back++) {
            nights.add(night(today.minusDays(back), hours));
        }
        return nights;
    }

    private static WorkoutInput session(String day, int effort, int minutes, SetInput... sets) {
        return new WorkoutInput(
                "w-" + day + effort, d(day), "Bulk", minutes, effort, List.of(sets), d(day).atTime(12, 0));
    }

    private static SetInput set(Exercise exercise, double added, int sets, int reps) {
        return new SetInput(exercise, 20, added, sets, reps);
    }

    private static CharacterInput input(LocalDate today, List<SleepNight> nights) {
        return new CharacterInput(
                today,
                MAN,
                List.of(),
                nights,
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(new WeightInput(d("2026-01-01"), 80)),
                List.of(),
                List.of(),
                Map.of(),
                AgendaInput.EMPTY,
                List.of(),
                LocalTime.NOON,
                List.of());
    }

    private static CharacterInput with(
            CharacterInput base,
            List<SleepNight> nights,
            List<LegacyNightInput> legacy,
            List<CheckinInput> checkins,
            List<WorkoutInput> sessions,
            List<ReadingInput> readings) {
        return new CharacterInput(
                base.today(),
                base.profile(),
                base.settings(),
                nights,
                legacy,
                checkins,
                base.answers(),
                sessions,
                readings,
                base.books(),
                base.weights(),
                base.vo2max(),
                base.folgas(),
                base.plans(),
                base.agenda(),
                base.focus(),
                base.localTime(),
                base.dailyAnswers());
    }

    private static CharacterState compute(CharacterInput input) {
        return CharacterEngine.compute(input, RULES);
    }

    @Test
    void howYouWokeChangesNothingInTheDerivedState() {
        List<SleepNight> fresh = lastSevenNights(FRIDAY, 7);
        List<SleepNight> tired = fresh.stream()
                .map(n -> new SleepNight(n.night(), n.sleptAt(), n.wokeAt(), 1, n.zone(), n.firstRecorded()))
                .toList();
        List<SleepNight> great = fresh.stream()
                .map(n -> new SleepNight(n.night(), n.sleptAt(), n.wokeAt(), 5, n.zone(), n.firstRecorded()))
                .toList();

        assertThat(compute(input(FRIDAY, tired)))
                .usingRecursiveComparison()
                .ignoringFieldsMatchingRegexes(".*wakeFeeling.*")
                .isEqualTo(compute(input(FRIDAY, great)));
    }

    @Test
    void measuredValuesAreTheSameUnderAnyEnergiaOrConditionAndAV0NightScoresNothing() {
        CharacterInput base = new CharacterInput(
                FRIDAY,
                MAN,
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(session("2026-11-20", 7, 60, set(Exercise.SUPINO_RETO_BARRA, 40, 3, 5))),
                List.of(),
                List.of(),
                List.of(new WeightInput(d("2026-01-01"), 80)),
                List.of(new Vo2Input(d("2026-11-25"), 46, "lab")),
                List.of(),
                Map.of(),
                AgendaInput.EMPTY,
                List.of(),
                LocalTime.NOON,
                List.of());
        List<WorkoutInput> measured = base.sessions();
        List<WorkoutInput> overload = new ArrayList<>(measured);
        for (int back = 1; back <= 14; back++) {
            overload.add(session(FRIDAY.minusDays(back).toString(), 10, 120, set(Exercise.LEG_PRESS, 100, 1, 10)));
        }

        CharacterState worn =
                compute(with(base, lastSevenNights(FRIDAY, 6), List.of(), List.of(), measured, List.of()));
        CharacterState rested =
                compute(with(base, lastSevenNights(FRIDAY, 8), List.of(), List.of(), measured, List.of()));
        CharacterState overloaded = compute(with(base, List.of(), List.of(), List.of(), overload, List.of()));

        assertThat(worn.status().energia().value().getAsDouble()).isCloseTo(16.0, within(1e-9));
        assertThat(rested.conditions()).extracting(Condition::code).contains(ConditionCode.DESCANSADO);
        assertThat(overloaded.conditions()).extracting(Condition::code).contains(ConditionCode.SOBRECARREGADO);
        // Durations are what was slept, however worn or rested the character is.
        assertThat(worn.nights().values()).hasSize(7).allMatch(night -> night.durationMinutes() == 360);
        assertThat(rested.nights().values()).hasSize(7).allMatch(night -> night.durationMinutes() == 480);
        assertThat(overloaded.nights()).isEmpty();
        for (CharacterState state : List.of(worn, rested, overloaded)) {
            assertThat(state.forca().lifts().getFirst().ratio().getAsDouble())
                    .isCloseTo(60 * (1 + 5 / 30.0) / 80, within(1e-9));
            assertThat(state.resistencia().vo2max().getAsDouble()).isCloseTo(46.0, within(1e-9));
            assertThat(state.records())
                    .filteredOn(r -> r.exercise() == Exercise.SUPINO_RETO_BARRA)
                    .singleElement()
                    .satisfies(r -> {
                        assertThat(r.value()).isEqualTo(60.0);
                        assertThat(r.reps()).isEqualTo(5);
                    });
        }
    }

    @Test
    void aV0NightCountsAsNoRecordAndAV1NightOfTheSameDateReplacesIt() {
        List<LegacyNightInput> legacy = List.of(
                new LegacyNightInput(d("2026-12-01"), "fiz"),
                new LegacyNightInput(d("2026-12-02"), "falhei"),
                new LegacyNightInput(d("2026-12-03"), "folga"));
        CharacterInput base = input(FRIDAY, List.of());

        CharacterState onlyLegacy = compute(with(base, List.of(), legacy, List.of(), List.of(), List.of()));

        assertThat(onlyLegacy.status().energia().value()).isEmpty();
        assertThat(onlyLegacy.vigor().nights()).isZero();
        assertThat(onlyLegacy.conditions()).isEmpty();
        assertThat(onlyLegacy.nights()).isEmpty();
        assertThat(onlyLegacy.weeks().week(Habit.SLEEP, d("2026-11-30")).count())
                .isZero();
        assertThat(onlyLegacy.legacyNights()).hasSize(3);

        CharacterState replaced =
                compute(with(base, List.of(night(d("2026-12-02"), 8)), legacy, List.of(), List.of(), List.of()));
        assertThat(replaced.legacyNights())
                .extracting(LegacyNightInput::night)
                .containsExactly(d("2026-12-01"), d("2026-12-03"));
        assertThat(replaced.nights()).containsOnlyKeys(d("2026-12-02"));
    }

    @Test
    void aDayWithNoRecordIsNeutralForDebtConditionsAndReading() {
        List<SleepNight> full = lastSevenNights(FRIDAY, 7.5);
        List<SleepNight> withHole = full.stream()
                .filter(n -> !n.night().equals(FRIDAY.minusDays(4)))
                .toList();
        List<ReadingInput> readings = List.of(new ReadingInput(
                "r", FRIDAY.minusDays(1), 1, 10, FRIDAY.minusDays(1).atTime(12, 0)));

        CharacterState complete = compute(with(input(FRIDAY, full), full, List.of(), List.of(), List.of(), readings));
        CharacterState hole = compute(with(input(FRIDAY, full), withHole, List.of(), List.of(), List.of(), readings));

        assertThat(hole.status().energia().value())
                .isEqualTo(complete.status().energia().value());
        assertThat(hole.conditions()).noneMatch(c -> c.kind() == ConditionKind.DEBUFF);
        assertThat(hole.weeks().week(Habit.READING, d("2026-11-29")).count()).isEqualTo(1);
        assertThat(hole.weeks().saude()).isEqualTo(100.0);
    }

    @Test
    void moodIsNormalWithNoRecordAndHappyWithGoodEnergiaAndNoCondition() {
        assertThat(compute(input(FRIDAY, List.of())).mood()).isEqualTo(Mood.NORMAL);

        // Two 7 h 30 nights with a late midpoint: Energia 100, one point each (not good), so no Descansado.
        List<SleepNight> nights = List.of(
                NightFixtures.nightAround("2026-12-02", "06:00", 450),
                NightFixtures.nightAround("2026-12-03", "06:00", 450));
        assertThat(compute(input(FRIDAY, nights)).mood()).isEqualTo(Mood.FELIZ);
    }

    @Test
    void moodIsTiredWithLowEnergiaOrPrivadoDeSono() {
        assertThat(compute(input(FRIDAY, lastSevenNights(FRIDAY, 6))).mood()).isEqualTo(Mood.CANSADO);
    }

    @Test
    void moodIsStressedWithEstresseFromSixty() {
        CharacterInput base = input(FRIDAY, List.of());
        CharacterInput stressed =
                with(base, List.of(), List.of(), List.of(new CheckinInput(FRIDAY, 4, 7, 4, 4)), List.of(), List.of());

        assertThat(compute(stressed).mood()).isEqualTo(Mood.ESTRESSADO);
    }

    @Test
    void moodIsRestedWhenDescansadoHolds() {
        assertThat(compute(input(FRIDAY, lastSevenNights(FRIDAY, 8))).mood()).isEqualTo(Mood.DESCANSADO);
    }

    @Test
    void moodIsProudForAnAchievementOfTheLastTwoDaysAndBeatsEveryOtherMood() {
        // A good Sono week (Sunday 11-22 to Saturday 11-28: five good nights from Monday 11-23) closed at Saturday's
        // end.
        LocalDate monday = d("2026-11-29");
        List<SleepNight> nights = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            nights.add(night(d("2026-11-23").plusDays(i), 8));
        }
        for (int back = 1; back <= 7; back++) {
            nights.add(night(monday.minusDays(back).plusDays(0), 5));
        }

        CharacterState proud =
                compute(with(input(monday, nights), distinct(nights), List.of(), List.of(), List.of(), List.of()));
        CharacterState later = compute(
                with(input(monday.plusDays(2), nights), distinct(nights), List.of(), List.of(), List.of(), List.of()));

        assertThat(proud.achievements()).extracting(Achievement::kind).contains(AchievementKind.GOOD_WEEK);
        assertThat(proud.mood()).isEqualTo(Mood.ORGULHOSO);
        assertThat(later.achievements()).isEmpty();
        assertThat(later.mood()).isNotEqualTo(Mood.ORGULHOSO);
    }

    @Test
    void goodWeekAchievementNamesItsWeek() {
        LocalDate sunday = d("2026-11-29");
        List<SleepNight> nights = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            nights.add(night(d("2026-11-23").plusDays(i), 8));
        }

        CharacterState state =
                compute(with(input(sunday, nights), distinct(nights), List.of(), List.of(), List.of(), List.of()));

        assertThat(state.achievements())
                .filteredOn(achievement -> achievement.kind() == AchievementKind.GOOD_WEEK)
                .extracting(Achievement::text)
                .containsExactly("Semana de 22/11: boa de sono");
    }

    private static List<SleepNight> distinct(List<SleepNight> nights) {
        Map<LocalDate, SleepNight> byDate = new java.util.TreeMap<>();
        nights.forEach(n -> byDate.putIfAbsent(n.night(), n));
        return List.copyOf(byDate.values());
    }

    @Test
    void aNewPersonalRecordInTheLastTwoDaysIsAnAchievement() {
        List<WorkoutInput> sessions = List.of(
                session("2026-11-20", 7, 60, set(Exercise.SUPINO_RETO_BARRA, 40, 3, 5)),
                session("2026-12-03", 7, 60, set(Exercise.SUPINO_RETO_BARRA, 50, 3, 5)));

        CharacterState state =
                compute(with(input(FRIDAY, List.of()), List.of(), List.of(), List.of(), sessions, List.of()));

        assertThat(state.achievements()).singleElement().satisfies(a -> {
            assertThat(a.kind()).isEqualTo(AchievementKind.RECORD);
            assertThat(a.text()).contains("Supino reto com barra");
        });
        assertThat(state.mood()).isEqualTo(Mood.ORGULHOSO);
    }

    @Test
    void recordAchievementNamesTheSetLoadAndReps() {
        List<WorkoutInput> sessions = List.of(
                session("2026-11-20", 7, 60, set(Exercise.SUPINO_RETO_BARRA, 10, 3, 6)),
                session("2026-12-03", 7, 60, set(Exercise.SUPINO_RETO_BARRA, 10, 3, 8)),
                session("2026-12-03", 8, 60, set(Exercise.LEG_PRESS, 80, 3, 12)),
                session("2026-12-04", 7, 60, set(Exercise.LEG_PRESS, 60, 3, 15)));

        CharacterState state =
                compute(with(input(FRIDAY, List.of()), List.of(), List.of(), List.of(), sessions, List.of()));

        // 30 kg x 8 beats 30 kg x 6 on reps at the same load; the lighter leg press with more reps is no record.
        assertThat(state.achievements())
                .filteredOn(a -> a.kind() == AchievementKind.RECORD)
                .extracting(Achievement::text)
                .containsExactly("Recorde em Supino reto com barra: 30 kg × 8.");
    }

    @Test
    void suggestionsFollowS1ToS6InOrder() {
        LocalDate wednesday = d("2026-12-02");
        Map<DayOfWeek, LocalTime> wake = new EnumMap<>(DayOfWeek.class);
        for (DayOfWeek day : DayOfWeek.values()) {
            wake.put(day, LocalTime.of(6, 0));
        }
        List<SleepNight> nights = new ArrayList<>();
        for (int back = 1; back <= 7; back++) {
            nights.add(NightFixtures.nightAround(wednesday.minusDays(back).toString(), "05:00", 360));
        }
        List<WorkoutInput> sessions = List.of(
                session("2026-12-01", 8, 60, set(Exercise.SUPINO_RETO_BARRA, 40, 4, 5)),
                session("2026-12-02", 10, 120, set(Exercise.LEG_PRESS, 100, 1, 10)));
        CharacterInput base = input(wednesday, nights);
        CharacterInput full = new CharacterInput(
                wednesday,
                MAN,
                List.of(new SettingsInput(d("2026-01-01"), Instant.parse("2026-01-01T00:00:00Z"), 3, 5, wake)),
                nights,
                List.of(),
                List.of(),
                List.of(),
                sessions,
                List.of(),
                List.of(),
                base.weights(),
                List.of(),
                List.of(),
                Map.of(),
                AgendaInput.EMPTY,
                List.of(),
                LocalTime.NOON,
                List.of());

        List<String> suggestions = compute(full).suggestions();

        assertThat(suggestions).hasSize(6);
        assertThat(suggestions.get(0)).startsWith("Fadiga alta:");
        assertThat(suggestions.get(1)).isEqualTo("Energia baixa: mire 8 h de sono nas próximas noites.");
        assertThat(suggestions.get(2)).isEqualTo("Evite treinar peito até amanhã.");
        assertThat(suggestions.get(3)).isEqualTo("Falta 1 treino para a meta; dias livres qui, sex, sáb.");
        assertThat(suggestions.get(4)).isEqualTo("Faltam 5 dias de leitura para a meta.");
        assertThat(suggestions.get(5))
                .isEqualTo("Seu despertar variou 120 min em média; regularidade é o que mais pesa no sono.");
    }

    @Test
    void noSuggestionIsEmittedWhenNoRuleHolds() {
        CharacterInput met = input(d("2026-12-05"), List.of());
        List<WorkoutInput> sessions =
                List.of(session("2026-11-30", 5, 40), session("2026-12-01", 5, 40), session("2026-12-02", 5, 40));
        List<ReadingInput> readings = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            readings.add(new ReadingInput(
                    "r" + i,
                    d("2026-11-30").plusDays(i),
                    1,
                    10,
                    d("2026-11-30").plusDays(i).atTime(12, 0)));
        }

        assertThat(compute(with(met, List.of(), List.of(), List.of(), sessions, readings))
                        .suggestions())
                .isEmpty();
    }

    @Test
    void plannedBlocksNotDoneChangeNothing() {
        List<SleepNight> nights = lastSevenNights(FRIDAY, 7.5);
        CharacterInput bare = with(input(FRIDAY, nights), nights, List.of(), List.of(), List.of(), List.of());
        AgendaInput planned = new AgendaInput(
                List.of(new SeriesInput(
                        1,
                        "Trabalho",
                        AgendaKind.TRABALHO,
                        null,
                        java.util.EnumSet.of(DayOfWeek.FRIDAY),
                        LocalTime.of(9, 0),
                        540,
                        d("2026-11-01"),
                        null,
                        0)),
                List.of(
                        new EventInput(2, null, null, FRIDAY, null, AgendaKind.TREINO, "A", null, null, false, 0),
                        new EventInput(3, null, null, FRIDAY, null, AgendaKind.LEITURA, null, null, null, false, 0)),
                Map.of(Habit.TRAINING, new HabitTime(LocalTime.of(18, 30), null)),
                Map.of());
        CharacterInput withPlan = new CharacterInput(
                bare.today(),
                bare.profile(),
                bare.settings(),
                bare.sleep(),
                bare.legacyNights(),
                bare.checkins(),
                bare.answers(),
                bare.sessions(),
                bare.readings(),
                bare.books(),
                bare.weights(),
                bare.vo2max(),
                bare.folgas(),
                AgendaEngine.plans(planned, FRIDAY.minusDays(1), FRIDAY.plusDays(1)),
                planned,
                bare.focus(),
                bare.localTime(),
                bare.dailyAnswers());

        CharacterState without = compute(bare);
        CharacterState with = compute(withPlan);

        assertThat(with.status()).isEqualTo(without.status());
        assertThat(with.conditions()).isEqualTo(without.conditions());
        assertThat(with.vigor()).isEqualTo(without.vigor());
        assertThat(with.sabedoria()).isEqualTo(without.sabedoria());
        assertThat(with.maturity()).isEqualTo(without.maturity());
        assertThat(with.achievements()).isEqualTo(without.achievements());
        assertThat(with.mood()).isEqualTo(without.mood());
        assertThat(with.weeks().saude()).isEqualTo(without.weeks().saude());
        for (Habit habit : Habit.values()) {
            assertThat(with.weeks().week(habit, d("2026-11-29")))
                    .isEqualTo(without.weeks().week(habit, d("2026-11-29")));
            assertThat(with.weeks().balance(habit)).isEqualTo(without.weeks().balance(habit));
            assertThat(with.weeks().streak(habit)).isEqualTo(without.weeks().streak(habit));
        }
    }
}
