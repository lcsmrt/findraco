package com.lcs.daruma.character.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.assertj.core.api.Assertions.within;

import com.lcs.daruma.profile.model.Sex;
import com.lcs.daruma.reading.model.KnowledgeArea;
import com.lcs.daruma.training.model.Exercise;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AttributeEngineTest {

    private static final Rules RULES = Rules.CURRENT;
    private static final LocalDate TODAY = LocalDate.parse("2026-12-07");
    private static final ProfileInput MAN_OF_30 = new ProfileInput(LocalDate.parse("1996-01-01"), Sex.M);

    private static LocalDate d(String date) {
        return LocalDate.parse(date);
    }

    private static WorkoutInput session(String day, String gym, SetInput... sets) {
        return new WorkoutInput("w-" + day + gym, d(day), gym, 60, 7, List.of(sets), d(day).atTime(12, 0));
    }

    private static SetInput set(Exercise exercise, double base, double added, int sets, int reps) {
        return new SetInput(exercise, base, added, sets, reps);
    }

    private static SetInput on(
            long machineId, String machine, Exercise exercise, double added, int sets, int reps, boolean unilateral) {
        return new SetInput(exercise, 0, added, sets, reps, machineId, machine, unilateral);
    }

    private static AttributeEngine engine(
            ProfileInput profile, List<WorkoutInput> sessions, List<WeightInput> weights, List<Vo2Input> vo2) {
        return new AttributeEngine(Map.of(), sessions, List.of(), List.of(), weights, vo2, profile, RULES);
    }

    private static AttributeEngine withNights(List<SleepNight> nights) {
        return new AttributeEngine(
                NightScoring.scoreAll(nights, RULES),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                MAN_OF_30,
                RULES);
    }

    private static List<SleepNight> identicalNights(int count) {
        List<SleepNight> nights = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            nights.add(NightFixtures.nightAround(TODAY.minusDays(count - i).toString(), "03:00", 480));
        }
        return nights;
    }

    @Test
    void aSetTotalLoadIsBasePlusAdded() {
        assertThat(set(Exercise.SUPINO_RETO_BARRA, 20, 10, 3, 8).totalKg()).isEqualTo(30.0);
    }

    @Test
    void vigorIsMeanPointsTimesOneHundredOverThreeOnTheLadder() {
        // 7 identical 8 h nights at 03:00: the first three have no regularity data (2 points), the last four have it
        // (3): 85.7 is Avançado III (80 to 95 in quarters of 3.75), and Avançado II starts at 87.5.
        Vigor vigor = withNights(identicalNights(7)).vigor(TODAY);

        assertThat(vigor.nights()).isEqualTo(7);
        assertThat(vigor.value().getAsDouble()).isCloseTo(18.0 / 7 * 100 / 3, within(1e-9));
        assertThat(vigor.level().orElseThrow().name()).isEqualTo("Avançado III");
        assertThat(vigor.level().orElseThrow().next()).contains("Avançado II");
        assertThat(vigor.nextValue().getAsDouble()).isCloseTo(87.5, within(1e-9));
    }

    @Test
    void vigorHasNoValueUnderSevenNights() {
        Vigor vigor = withNights(identicalNights(6)).vigor(TODAY);

        assertThat(vigor.value()).isEmpty();
        assertThat(vigor.level()).isEmpty();
        assertThat(vigor.nextValue()).isEmpty();
    }

    /** {@code count} nights up to the day before {@link #TODAY}, each scored {@code points}. */
    private static AttributeEngine withScoredNights(int count, int points) {
        Map<LocalDate, NightScore> scored = new java.util.TreeMap<>();
        for (int i = 0; i < count; i++) {
            SleepNight night =
                    NightFixtures.nightAround(TODAY.minusDays(count - i).toString(), "03:00", 480);
            scored.put(
                    night.night(),
                    new NightScore(
                            night,
                            480,
                            java.time.LocalTime.of(3, 0),
                            true,
                            true,
                            Optional.empty(),
                            false,
                            points,
                            true));
        }
        return new AttributeEngine(scored, List.of(), List.of(), List.of(), List.of(), List.of(), MAN_OF_30, RULES);
    }

    private static final ProfileInput MAN_OF_28 = new ProfileInput(LocalDate.parse("1998-06-01"), Sex.M);
    private static final List<WeightInput> AT_62 = List.of(new WeightInput(LocalDate.parse("2026-11-01"), 62));

    private static LiftResult liftOf(Forca forca, Exercise exercise) {
        return forca.lifts().stream()
                .filter(lift -> lift.exercise() == exercise)
                .findFirst()
                .orElseThrow();
    }

    @Test
    void forcaReadsOnlySetsOfOneToTenRepsOfTheSixRulerLifts() {
        List<WorkoutInput> sessions = List.of(session(
                "2026-12-05",
                "Bulk",
                set(Exercise.SUPINO_RETO_BARRA, 20, 30, 3, 12),
                set(Exercise.SUPINO_RETO_BARRA, 20, 10, 3, 8),
                set(Exercise.LEG_PRESS, 0, 300, 4, 5),
                set(Exercise.REMADA_CURVADA_BARRA, 20, 20, 3, 8),
                set(Exercise.BARRA_FIXA, 0, 0, 3, 8)));

        Forca forca = engine(MAN_OF_28, sessions, AT_62, List.of()).forca(TODAY);

        assertThat(forca.lifts())
                .extracting(LiftResult::exercise)
                .containsExactlyInAnyOrder(
                        Exercise.SUPINO_RETO_BARRA, Exercise.REMADA_CURVADA_BARRA, Exercise.BARRA_FIXA);
        // The 50 kg x 12 set would estimate 70 kg, more than 30 kg x 8 (38 kg), yet it is above 10 reps.
        assertThat(liftOf(forca, Exercise.SUPINO_RETO_BARRA).source()).contains(new SourceSet(30, 8, false));
        assertThat(liftOf(forca, Exercise.SUPINO_RETO_BARRA).ratio().getAsDouble())
                .isCloseTo(30 * (1 + 8 / 30.0) / 62, within(1e-9));
        // The cap sits at 10: a set of 10 reps counts, a set of 11 does not.
        assertThat(engine(
                                MAN_OF_28,
                                List.of(session("2026-12-05", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 10, 3, 10))),
                                AT_62,
                                List.of())
                        .forca(TODAY)
                        .lifts())
                .hasSize(1)
                .allSatisfy(lift -> assertThat(lift.source()).contains(new SourceSet(30, 10, false)));
        assertThat(engine(
                                MAN_OF_28,
                                List.of(session("2026-12-05", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 10, 3, 11))),
                                AT_62,
                                List.of())
                        .forca(TODAY)
                        .lifts())
                .allSatisfy(lift -> assertThat(lift.source()).isEmpty());
    }

    @Test
    void ratioIsTheSetEstimateOverBodyweightRankedOnTheSexRuler() {
        List<WorkoutInput> sessions =
                List.of(session("2026-12-05", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 5, 3, 10)));
        ProfileInput womanOf28 = new ProfileInput(d("1998-06-01"), Sex.F);

        LiftResult man = engine(MAN_OF_28, sessions, AT_62, List.of())
                .forca(TODAY)
                .lifts()
                .getFirst();
        LiftResult woman = engine(womanOf28, sessions, AT_62, List.of())
                .forca(TODAY)
                .lifts()
                .getFirst();

        // 25 x (1 + 10/30) / 62 = 0.5376: past the man's 0.50 (position 5) toward his 0.75 (20), Iniciante III; past
        // the woman's 0.50 (position 20) toward her 0.75 (50), Praticante IV.
        assertThat(man.ratio().getAsDouble()).isCloseTo(25 * (1 + 10 / 30.0) / 62, within(1e-9));
        assertThat(man.level().orElseThrow().name()).isEqualTo("Iniciante III");
        assertThat(man.source()).contains(new SourceSet(25, 10, false));
        assertThat(man.needsShortSet()).isFalse();
        assertThat(woman.ratio()).isEqualTo(man.ratio());
        assertThat(woman.level().orElseThrow().name()).isEqualTo("Praticante IV");
    }

    @Test
    void rowAndPullUpRankOnTheirRulersWithBodyweightInThePullUp() {
        List<WorkoutInput> sessions = List.of(session(
                "2026-12-05",
                "Bulk",
                set(Exercise.REMADA_CURVADA_BARRA, 20, 20, 3, 8),
                set(Exercise.BARRA_FIXA, 0, 0, 3, 8)));

        Forca forca = engine(MAN_OF_28, sessions, AT_62, List.of()).forca(TODAY);

        LiftResult row = liftOf(forca, Exercise.REMADA_CURVADA_BARRA);
        LiftResult pullUp = liftOf(forca, Exercise.BARRA_FIXA);
        // Row 40 x (1 + 8/30) / 62 = 0.817 on 0.75 (20) to 1.00 (50): position 28.0, Praticante III.
        assertThat(row.ratio().getAsDouble()).isCloseTo(40 * (1 + 8 / 30.0) / 62, within(1e-9));
        assertThat(row.level().orElseThrow().name()).isEqualTo("Praticante III");
        // Pull-up (62 + 0) x (1 + 8/30) / 62 = 1.267 on 1.20 (20) to 1.45 (50): position 28.0, Praticante III; its
        // set is the added load on the body.
        assertThat(pullUp.ratio().getAsDouble()).isCloseTo(1 + 8 / 30.0, within(1e-9));
        assertThat(pullUp.level().orElseThrow().name()).isEqualTo("Praticante III");
        assertThat(pullUp.source()).contains(new SourceSet(0, 8, true));
    }

    @Test
    void aBetterRulerSetMovesTheLiftUpTheLadder() {
        List<WorkoutInput> sessions = List.of(
                session("2026-11-20", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 5, 3, 10)),
                session("2026-12-05", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 7.5, 3, 10)));
        AttributeEngine engine = engine(MAN_OF_28, sessions, AT_62, List.of());

        Level before = engine.forca(d("2026-11-21")).lifts().getFirst().level().orElseThrow();
        Level after = engine.forca(TODAY).lifts().getFirst().level().orElseThrow();

        // Ratios 0.5376 and 0.5914 on 0.50 (5) to 0.75 (20): positions 7.26 and 10.48.
        assertThat(before.name()).isEqualTo("Iniciante III");
        assertThat(after.name()).isEqualTo("Iniciante II");
        assertThat(after.position()).isGreaterThan(before.position());
    }

    @Test
    void liftWithOnlySetsAboveTenRepsHasNoLevelAndAsksForAShortSet() {
        List<WorkoutInput> sessions =
                List.of(session("2026-12-05", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 10, 3, 12)));

        Forca forca = engine(MAN_OF_28, sessions, AT_62, List.of()).forca(TODAY);

        LiftResult bench = forca.lifts().getFirst();
        assertThat(bench.exercise()).isEqualTo(Exercise.SUPINO_RETO_BARRA);
        assertThat(bench.needsShortSet()).isTrue();
        assertThat(bench.source()).isEmpty();
        assertThat(bench.ratio()).isEmpty();
        assertThat(bench.level()).isEmpty();
        assertThat(bench.nextKg()).isEmpty();
        assertThat(bench.lastSetOn()).isEqualTo(d("2026-12-05"));
        assertThat(forca.level()).isEmpty();
    }

    @Test
    void epleyGivesSeventyForSixtyByFiveTheLoadForOneRepAndNothingAboveTwelve() {
        assertThat(AttributeEngine.epley(60, 5, 12).getAsDouble()).isCloseTo(70.0, within(1e-9));
        assertThat(AttributeEngine.epley(100, 1, 12).getAsDouble()).isEqualTo(100.0);
        assertThat(AttributeEngine.epley(40, 13, 12)).isEmpty();
        assertThat(AttributeEngine.epley(40, 12, 12)).isPresent();
    }

    @Test
    void forcaRanksEachLiftOnTheLadderAndTheAttributeOnTheMeanPosition() {
        List<WeightInput> weight = List.of(new WeightInput(d("2026-11-01"), 80));
        AttributeEngine both = engine(
                MAN_OF_30,
                List.of(session(
                        "2026-12-05",
                        "Bulk",
                        set(Exercise.SUPINO_RETO_BARRA, 20, 45, 3, 5),
                        set(Exercise.AGACHAMENTO_LIVRE, 20, 90, 3, 5))),
                weight,
                List.of());

        Forca forca = both.forca(TODAY);

        // Bench 65 x 5: ratio 0.9479 on 0.75 (20) to 1.25 (50) is position 31.875. Squat 110 x 5: ratio 1.604 on 1.50
        // (50) to 2.25 (80) is position 54.17. Their mean 43.02 is Praticante I.
        LiftResult bench = liftOf(forca, Exercise.SUPINO_RETO_BARRA);
        assertThat(bench.source()).contains(new SourceSet(65, 5, false));
        assertThat(bench.ratio().getAsDouble()).isCloseTo(0.9479, within(1e-4));
        assertThat(bench.level().orElseThrow().name()).isEqualTo("Praticante III");
        assertThat(bench.level().orElseThrow().position()).isCloseTo(31.875, within(1e-2));
        assertThat(liftOf(forca, Exercise.AGACHAMENTO_LIVRE)
                        .level()
                        .orElseThrow()
                        .name())
                .isEqualTo("Intermediário III");
        assertThat(forca.level().orElseThrow().position()).isCloseTo(43.02, within(1e-2));
        assertThat(forca.level().orElseThrow().name()).isEqualTo("Praticante I");

        // A lift with only 12-rep sets has no level, and the attribute is the bench's alone.
        Forca mixed = engine(
                        MAN_OF_30,
                        List.of(session(
                                "2026-12-05",
                                "Bulk",
                                set(Exercise.SUPINO_RETO_BARRA, 20, 45, 3, 5),
                                set(Exercise.LEVANTAMENTO_TERRA, 20, 100, 3, 12))),
                        weight,
                        List.of())
                .forca(TODAY);
        assertThat(liftOf(mixed, Exercise.LEVANTAMENTO_TERRA).needsShortSet()).isTrue();
        assertThat(liftOf(mixed, Exercise.LEVANTAMENTO_TERRA).level()).isEmpty();
        assertThat(mixed.level().orElseThrow().name()).isEqualTo("Praticante III");
    }

    @Test
    void aboveEliteTheRatioExtrapolatesToOneHundredAndCapsAtLendaI() {
        List<WeightInput> weight = List.of(new WeightInput(d("2026-11-01"), 80));
        java.util.function.Function<Double, LiftResult> bench = kg -> liftOf(
                engine(
                                MAN_OF_30,
                                List.of(session(
                                        "2026-12-05", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, kg - 20, 1, 1))),
                                weight,
                                List.of())
                        .forca(TODAY),
                Exercise.SUPINO_RETO_BARRA);

        // Ratio 2.5 on 2.00 (95) to 3.00 (100): position 97.5.
        assertThat(bench.apply(200.0).level().orElseThrow().name()).isEqualTo("Mestre II");
        for (double kg : new double[] {240.0, 250.0}) {
            assertThat(bench.apply(kg).level().orElseThrow().name()).isEqualTo("Lenda I");
            assertThat(bench.apply(kg).nextKg()).isEmpty();
        }
    }

    @Test
    void aLevelFallsWhenDetrainingLowersItsMeasure() {
        List<WeightInput> weight = List.of(new WeightInput(d("2026-11-01"), 80));
        AttributeEngine engine = engine(
                MAN_OF_30,
                List.of(session("2026-12-05", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 45, 3, 5))),
                weight,
                List.of());

        // 63 days on: 9 whole weeks, 6 past the 3 of grace -> x 0.91, ratio 0.8626, position 26.76.
        assertThat(engine.forca(TODAY).lifts().getFirst().level().orElseThrow().name())
                .isEqualTo("Praticante III");
        assertThat(engine.forca(d("2027-02-06"))
                        .lifts()
                        .getFirst()
                        .level()
                        .orElseThrow()
                        .name())
                .isEqualTo("Praticante IV");
    }

    @Test
    void nextLoadIsTheSourceRepsLoadThatReachesTheNextDivisionRoundedUp() {
        List<WeightInput> weight = List.of(new WeightInput(d("2026-11-01"), 80));
        List<WorkoutInput> bench =
                List.of(session("2026-12-05", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 45, 3, 5)));

        LiftResult at30 =
                engine(MAN_OF_30, bench, weight, List.of()).forca(TODAY).lifts().getFirst();
        LiftResult at50 = engine(new ProfileInput(d("1976-01-01"), Sex.M), bench, weight, List.of())
                .forca(TODAY)
                .lifts()
                .getFirst();
        LiftResult pullUp = liftOf(
                engine(
                                MAN_OF_30,
                                List.of(session("2026-12-05", "Bulk", set(Exercise.BARRA_FIXA, 0, 0, 3, 8))),
                                weight,
                                List.of())
                        .forca(TODAY),
                Exercise.BARRA_FIXA);

        // Praticante II starts at ratio 1.0 (estimate 80, 68.57 at 5 reps): 70. At 50 years (x 1.10) the next division
        // after Praticante II is Praticante I at ratio 1.125: 72.5. Pull-up: 83.68 total, 3.68 added: 5.
        assertThat(at30.nextKg().getAsDouble()).isEqualTo(70.0);
        assertThat(at50.level().orElseThrow().name()).isEqualTo("Praticante II");
        assertThat(at50.nextKg().getAsDouble()).isEqualTo(72.5);
        assertThat(pullUp.nextKg().getAsDouble()).isEqualTo(5.0);

        // The inverse can land exactly on a 2.5 kg step whose forward ranking stays a float hair under the start: 35 kg
        // x 10
        // is still Iniciante III, so the next load must be one that truly reaches Iniciante II.
        List<WorkoutInput> tenReps =
                List.of(session("2026-12-05", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 10, 3, 10)));
        LiftResult at30x10 = engine(MAN_OF_30, tenReps, weight, List.of())
                .forca(TODAY)
                .lifts()
                .getFirst();
        double next = at30x10.nextKg().getAsDouble();
        List<WorkoutInput> atNext =
                List.of(session("2026-12-05", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, next - 20, 3, 10)));
        LiftResult reached = engine(MAN_OF_30, atNext, weight, List.of())
                .forca(TODAY)
                .lifts()
                .getFirst();
        assertThat(next).isGreaterThan(30.0).isNotEqualTo(35.0);
        assertThat(reached.level().orElseThrow().step())
                .isGreaterThan(at30x10.level().orElseThrow().step());
    }

    @Test
    void vigorIsItsOwnPositionAndSabedoriaRanksThePagesOfTheLastYear() {
        Vigor vigor = withScoredNights(7, 2).vigor(TODAY);
        BookInput book = new BookInput(1, "Sapiens", KnowledgeArea.HISTORIA, 5000);
        java.util.function.Function<List<ReadingInput>, Sabedoria> wisdom = readings -> new AttributeEngine(
                        Map.of(), List.of(), readings, List.of(book), List.of(), List.of(), MAN_OF_30, RULES)
                .sabedoria(TODAY);

        // 7 nights of 2 points: 66.7 is Experiente IV (65 to 68.75).
        assertThat(vigor.value().getAsDouble()).isCloseTo(200.0 / 3, within(1e-9));
        assertThat(vigor.level().orElseThrow().name()).isEqualTo("Experiente IV");
        // 600 pages inside the last 365 days and 300 pages 400 days before: 600 is 28.4, Praticante III.
        Sabedoria year = wisdom.apply(List.of(
                new ReadingInput(
                        "a", TODAY.minusDays(10), 1, 600, TODAY.minusDays(10).atTime(12, 0)),
                new ReadingInput(
                        "b", TODAY.minusDays(400), 1, 300, TODAY.minusDays(400).atTime(12, 0))));
        assertThat(year.pagesYear()).isEqualTo(600);
        assertThat(year.totalPages()).isEqualTo(900);
        assertThat(year.level().name()).isEqualTo("Praticante III");
        assertThat(wisdom.apply(List.of()).level().name()).isEqualTo("Iniciante IV");
    }

    @Test
    void nextVo2maxVigorAndPagesReachTheNextDivision() {
        Resistencia vo2 = engine(MAN_OF_30, List.of(), List.of(), List.of(new Vo2Input(TODAY, 42.5, "lab")))
                .resistencia(TODAY);
        BookInput book = new BookInput(1, "Sapiens", KnowledgeArea.HISTORIA, 5000);
        AttributeEngine reader = new AttributeEngine(
                Map.of(),
                List.of(),
                List.of(new ReadingInput(
                        "a", TODAY.minusDays(10), 1, 600, TODAY.minusDays(10).atTime(12, 0))),
                List.of(book),
                List.of(),
                List.of(),
                MAN_OF_30,
                RULES);

        // Intermediário III starts at position 53.75: VO2max 42.906 rounds up to 43.0. Experiente III starts at
        // 68.75: 68.8. Praticante II starts at 35: 875 pages, and from none, Iniciante III at 5: 62.5 pages is 63.
        assertThat(vo2.nextVo2max().getAsDouble()).isCloseTo(43.0, within(1e-9));
        assertThat(withScoredNights(7, 2).vigor(TODAY).nextValue().getAsDouble())
                .isCloseTo(68.8, within(1e-9));
        assertThat(reader.sabedoria(TODAY).nextPages().getAsInt()).isEqualTo(875);
        // A woman of 76 at 32.4: Avançado II starts at exactly 33.8 in decimal, a float hair above in position terms,
        // so
        // the next VO2max must be one that ranks Avançado II or above.
        ProfileInput woman76 = new ProfileInput(d("1950-06-01"), Sex.F);
        Resistencia older = engine(woman76, List.of(), List.of(), List.of(new Vo2Input(TODAY, 32.4, "lab")))
                .resistencia(TODAY);
        Resistencia atNext = engine(
                        woman76,
                        List.of(),
                        List.of(),
                        List.of(new Vo2Input(TODAY, older.nextVo2max().getAsDouble(), "lab")))
                .resistencia(TODAY);
        assertThat(atNext.level().orElseThrow().step())
                .isGreaterThan(older.level().orElseThrow().step());
        assertThat(engine(MAN_OF_30, List.of(), List.of(), List.of())
                        .sabedoria(TODAY)
                        .nextPages()
                        .getAsInt())
                .isEqualTo(63);
    }

    @Test
    void aHeavyLegPressChangesNoForcaLevelAndAboveFortyAddsOnePercentPerYear() {
        List<WorkoutInput> sessions = List.of(
                session("2026-12-05", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 40, 3, 5)),
                session("2026-12-05", "Bulk", set(Exercise.LEG_PRESS, 0, 300, 4, 10)));
        List<WeightInput> weight = List.of(new WeightInput(d("2026-11-01"), 80));
        ProfileInput man50 = new ProfileInput(d("1976-01-01"), Sex.M);

        Forca young =
                engine(MAN_OF_30, sessions.subList(0, 1), weight, List.of()).forca(TODAY);
        Forca withLegPress = engine(MAN_OF_30, sessions, weight, List.of()).forca(TODAY);
        Forca older = engine(man50, sessions, weight, List.of()).forca(TODAY);

        assertThat(withLegPress.lifts()).extracting(LiftResult::exercise).containsExactly(Exercise.SUPINO_RETO_BARRA);
        assertThat(withLegPress.level()).isEqualTo(young.level());
        assertThat(older.lifts().getFirst().ratio().getAsDouble()).isCloseTo(0.875 * 1.10, within(1e-9));
    }

    @Test
    void withoutBodyweightBirthDateOrSexForcaShowsTheSetWithoutLevel() {
        List<WorkoutInput> sessions =
                List.of(session("2026-12-05", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 40, 3, 5)));

        Forca noWeight = engine(MAN_OF_30, sessions, List.of(), List.of()).forca(TODAY);
        Forca noSex = engine(
                        new ProfileInput(d("1996-01-01"), null),
                        sessions,
                        List.of(new WeightInput(d("2026-11-01"), 80)),
                        List.of())
                .forca(TODAY);

        for (Forca forca : List.of(noWeight, noSex)) {
            assertThat(forca.profileMissing()).isTrue();
            assertThat(forca.lifts().getFirst().source()).contains(new SourceSet(60, 5, false));
            assertThat(forca.lifts().getFirst().ratio()).isEmpty();
            assertThat(forca.lifts().getFirst().level()).isEmpty();
            assertThat(forca.level()).isEmpty();
        }
    }

    @Test
    void resistenciaRanksVo2maxBetweenTheFloorTheCooperPointsAndTheTop() {
        java.util.function.Function<Double, Resistencia> man =
                value -> engine(MAN_OF_30, List.of(), List.of(), List.of(new Vo2Input(TODAY, value, "lab")))
                        .resistencia(TODAY);

        // Man of 30 (band 30-39: 40.5 / 44.0 / 48.3 / 54.0 at positions 40 / 60 / 80 / 95; 15 is 0, 81 is 100).
        assertThat(man.apply(42.5).level().orElseThrow().name()).isEqualTo("Intermediário IV");
        assertThat(man.apply(25.0).level().orElseThrow().name()).isEqualTo("Iniciante I");
        assertThat(man.apply(15.0).level().orElseThrow().name()).isEqualTo("Iniciante IV");
        assertThat(man.apply(10.0).level().orElseThrow().name()).isEqualTo("Iniciante IV");
        assertThat(man.apply(81.0).level().orElseThrow().name()).isEqualTo("Lenda I");
        assertThat(man.apply(90.0).level().orElseThrow().name()).isEqualTo("Lenda I");
        assertThat(man.apply(42.5).source()).isEqualTo("lab");
        // A man of 45 reads the 40-49 band (38.5 / 42.4 / 46.4 / 52.5): 47 is 81.5, Avançado IV, where the 30s band
        // would give Experiente I.
        Resistencia older = engine(
                        new ProfileInput(d("1981-01-01"), Sex.M),
                        List.of(),
                        List.of(),
                        List.of(new Vo2Input(TODAY, 47, "lab")))
                .resistencia(TODAY);
        assertThat(older.level().orElseThrow().name()).isEqualTo("Avançado IV");
    }

    @Test
    void forcaDecaysAfterThreeWeeksDownToSeventyFivePercent() {
        List<WorkoutInput> sessions =
                List.of(session("2026-09-28", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 40, 3, 5)));
        List<WeightInput> weight = List.of(new WeightInput(d("2026-01-01"), 80));

        // 70 days later: 10 whole weeks, 7 beyond the 3 of grace -> x 0.895 (the last session ever, out of the 60
        // days).
        assertThat(engine(MAN_OF_30, sessions, weight, List.of())
                        .forca(d("2026-12-07"))
                        .lifts()
                        .getFirst()
                        .ratio()
                        .getAsDouble())
                .isCloseTo(70 * 0.895 / 80, within(1e-9));
        // Within the grace nothing decays.
        assertThat(engine(MAN_OF_30, sessions, weight, List.of())
                        .forca(d("2026-10-18"))
                        .lifts()
                        .getFirst()
                        .ratio()
                        .getAsDouble())
                .isCloseTo(70.0 / 80, within(1e-9));
        // A year later it stops at 75%.
        assertThat(engine(MAN_OF_30, sessions, weight, List.of())
                        .forca(d("2027-09-28"))
                        .lifts()
                        .getFirst()
                        .ratio()
                        .getAsDouble())
                .isCloseTo(70 * 0.75 / 80, within(1e-9));
    }

    @Test
    void resistenciaDecaysAfterTwoWeeksWithoutASessionDownToEightyPercent() {
        List<Vo2Input> vo2 = List.of(new Vo2Input(d("2026-10-01"), 50, "lab"));

        // 8 whole weeks, 6 beyond 2 -> x 0.91; the stale flag follows the measurement's age (> 120 days).
        Resistencia decayed = engine(MAN_OF_30, List.of(), List.of(), vo2).resistencia(d("2026-11-26"));
        assertThat(decayed.vo2max().getAsDouble()).isCloseTo(50 * 0.91, within(1e-9));
        assertThat(decayed.stale()).isFalse();
        // A session after the measurement restarts the count.
        List<WorkoutInput> trained = List.of(session("2026-11-20", "Bulk"));
        assertThat(engine(MAN_OF_30, trained, List.of(), vo2)
                        .resistencia(d("2026-11-26"))
                        .vo2max()
                        .getAsDouble())
                .isCloseTo(50.0, within(1e-9));
        Resistencia old = engine(MAN_OF_30, List.of(), List.of(), vo2).resistencia(d("2027-06-01"));
        assertThat(old.vo2max().getAsDouble()).isCloseTo(50 * 0.80, within(1e-9));
        assertThat(old.stale()).isTrue();
    }

    @Test
    void sabeoriaCarriesTotalPagesPagesPerAreaAndBooksFinished() {
        BookInput short1 = new BookInput(1, "Meditações", KnowledgeArea.FILOSOFIA, 100);
        BookInput long1 = new BookInput(2, "Sapiens", KnowledgeArea.HISTORIA, 500);
        List<ReadingInput> readings = List.of(
                new ReadingInput("a", d("2026-12-01"), 1, 60, d("2026-12-01").atTime(12, 0)),
                new ReadingInput("b", d("2026-12-02"), 1, 40, d("2026-12-02").atTime(12, 0)),
                new ReadingInput("c", d("2026-12-02"), 2, 30, d("2026-12-02").atTime(12, 0)));
        AttributeEngine engine = new AttributeEngine(
                Map.of(), List.of(), readings, List.of(short1, long1), List.of(), List.of(), MAN_OF_30, RULES);

        Sabedoria sabedoria = engine.sabedoria(TODAY);

        assertThat(sabedoria.totalPages()).isEqualTo(130);
        assertThat(sabedoria.pagesByArea())
                .containsEntry(KnowledgeArea.FILOSOFIA, 100)
                .containsEntry(KnowledgeArea.HISTORIA, 30);
        assertThat(sabedoria.booksFinished()).isEqualTo(1);
    }

    @Test
    void recordsHoldTheHeaviestSetPerExerciseAndPerGymOffTheRulerTheLongestGoodRunAndTheMostPages() {
        List<WorkoutInput> sessions = List.of(
                session("2026-11-01", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 40, 3, 5)),
                session("2026-11-20", "Bernal", set(Exercise.SUPINO_RETO_BARRA, 10, 60, 3, 5)),
                session("2026-11-10", "Bulk", set(Exercise.LEG_PRESS, 0, 100, 3, 10)),
                session("2026-11-12", "Bernal", set(Exercise.LEG_PRESS, 0, 80, 3, 10)),
                session("2026-11-30", "Bulk", set(Exercise.LEG_PRESS, 0, 120, 3, 10)));
        List<ReadingInput> readings = List.of(
                new ReadingInput("a", d("2026-12-01"), 1, 20, d("2026-12-01").atTime(12, 0)),
                new ReadingInput("b", d("2026-12-01"), 1, 15, d("2026-12-01").atTime(12, 0)),
                new ReadingInput("c", d("2026-12-03"), 1, 30, d("2026-12-03").atTime(12, 0)));
        AttributeEngine engine = new AttributeEngine(
                NightScoring.scoreAll(identicalNights(5), RULES),
                sessions,
                readings,
                List.of(new BookInput(1, "x", KnowledgeArea.OUTRA, 900)),
                List.of(),
                List.of(),
                MAN_OF_30,
                RULES);

        List<PersonalRecord> records = engine.records(TODAY);

        assertThat(records)
                .filteredOn(r -> r.exercise() == Exercise.SUPINO_RETO_BARRA)
                .singleElement()
                .satisfies(r -> {
                    assertThat(r.gym()).isNull();
                    assertThat(r.value()).isEqualTo(70.0);
                    assertThat(r.reps()).isEqualTo(5);
                    assertThat(r.date()).isEqualTo(d("2026-11-20"));
                });
        assertThat(records).filteredOn(r -> r.exercise() == Exercise.LEG_PRESS).hasSize(2);
        assertThat(records)
                .filteredOn(r -> r.exercise() == Exercise.LEG_PRESS && "Bulk".equals(r.gym()))
                .singleElement()
                .satisfies(r -> assertThat(r.date()).isEqualTo(d("2026-11-30")));
        assertThat(records)
                .filteredOn(r -> r.kind() == RecordKind.GOOD_NIGHT_RUN)
                .singleElement()
                .satisfies(r -> {
                    assertThat(r.value()).isEqualTo(5.0);
                    assertThat(r.date()).isEqualTo(TODAY.minusDays(1));
                });
        assertThat(records)
                .filteredOn(r -> r.kind() == RecordKind.PAGES_IN_A_DAY)
                .singleElement()
                .satisfies(r -> {
                    assertThat(r.value()).isEqualTo(35.0);
                    assertThat(r.date()).isEqualTo(d("2026-12-01"));
                });
    }

    @Test
    void progressionIsPerGymExceptForRulerLiftsWhichCompareTotalLoadAcrossGyms() {
        List<WorkoutInput> sessions = List.of(
                session("2026-11-01", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 10, 3, 5)),
                session("2026-11-08", "Bernal", set(Exercise.SUPINO_RETO_BARRA, 10, 20, 3, 5)),
                session("2026-11-01", "Bulk", set(Exercise.LEG_PRESS, 0, 100, 3, 10)),
                session("2026-11-08", "Bernal", set(Exercise.LEG_PRESS, 0, 200, 3, 10)));

        List<ExerciseProgression> progression =
                engine(MAN_OF_30, sessions, List.of(), List.of()).progression();

        assertThat(progression)
                .filteredOn(p -> p.exercise() == Exercise.SUPINO_RETO_BARRA)
                .singleElement()
                .satisfies(p -> {
                    assertThat(p.gym()).isNull();
                    assertThat(p.points()).extracting(ProgressPoint::kg).containsExactly(30.0, 30.0);
                });
        assertThat(progression)
                .filteredOn(p -> p.exercise() == Exercise.LEG_PRESS)
                .hasSize(2)
                .allSatisfy(p -> {
                    assertThat(p.gym()).isNotNull();
                    assertThat(p.points()).hasSize(1);
                });
    }

    @Test
    void progressionIsPerMachineAndRulerLiftsStayAcrossGyms() {
        List<WorkoutInput> sessions = List.of(
                session("2026-11-01", "Bernal", on(1, "Cadeira flexora", Exercise.CADEIRA_FLEXORA, 40, 3, 10, false)),
                session("2026-11-03", "Bernal", on(2, "Mesa flexora", Exercise.CADEIRA_FLEXORA, 30, 3, 10, false)),
                session(
                        "2026-11-05",
                        "Bulk",
                        on(3, "Supino reto com barra", Exercise.SUPINO_RETO_BARRA, 40, 3, 5, false)),
                session(
                        "2026-11-07",
                        "Bernal",
                        on(4, "Supino reto com barra", Exercise.SUPINO_RETO_BARRA, 50, 3, 5, false)));

        List<ExerciseProgression> progression =
                engine(MAN_OF_30, sessions, List.of(), List.of()).progression();

        assertThat(progression)
                .filteredOn(p -> p.exercise() == Exercise.CADEIRA_FLEXORA)
                .extracting(ExerciseProgression::gym, ExerciseProgression::machine)
                .containsExactlyInAnyOrder(tuple("Bernal", "Cadeira flexora"), tuple("Bernal", "Mesa flexora"));
        assertThat(progression)
                .filteredOn(p -> p.exercise() == Exercise.SUPINO_RETO_BARRA)
                .singleElement()
                .satisfies(p -> {
                    assertThat(p.gym()).isNull();
                    assertThat(p.machine()).isNull();
                    assertThat(p.points()).hasSize(2);
                });
    }

    @Test
    void unilateralSetsMakeTheirOwnLine() {
        List<WorkoutInput> sessions = List.of(session(
                "2026-11-10",
                "Bernal",
                on(5, "Panturrilha em pé", Exercise.PANTURRILHA_EM_PE, 40, 1, 8, true),
                on(5, "Panturrilha em pé", Exercise.PANTURRILHA_EM_PE, 60, 2, 12, false)));

        List<ExerciseProgression> progression =
                engine(MAN_OF_30, sessions, List.of(), List.of()).progression();

        assertThat(progression)
                .filteredOn(p -> p.exercise() == Exercise.PANTURRILHA_EM_PE)
                .hasSize(2)
                .satisfiesExactlyInAnyOrder(
                        p -> {
                            assertThat(p.unilateral()).isTrue();
                            assertThat(p.points()).extracting(ProgressPoint::kg).containsExactly(40.0);
                        },
                        p -> {
                            assertThat(p.unilateral()).isFalse();
                            assertThat(p.points()).extracting(ProgressPoint::kg).containsExactly(60.0);
                        });
    }

    @Test
    void unilateralSetsAreLeftOutOfForca() {
        SetInput bilateral = new SetInput(Exercise.AGACHAMENTO_LIVRE, 20, 60, 3, 5, 7, "Agachamento livre", false);
        SetInput unilateral = new SetInput(Exercise.AGACHAMENTO_LIVRE, 20, 120, 1, 5, 7, "Agachamento livre", true);
        List<WeightInput> weights = List.of(new WeightInput(d("2026-11-01"), 80));

        LiftResult without = engine(MAN_OF_30, List.of(session("2026-12-05", "Bulk", bilateral)), weights, List.of())
                .forca(TODAY)
                .lifts()
                .getFirst();
        LiftResult with = engine(
                        MAN_OF_30, List.of(session("2026-12-05", "Bulk", bilateral, unilateral)), weights, List.of())
                .forca(TODAY)
                .lifts()
                .getFirst();

        assertThat(without.ratio().getAsDouble()).isCloseTo(80 * (1 + 5 / 30.0) / 80, within(1e-9));
        assertThat(with.source()).contains(new SourceSet(80, 5, false));
        assertThat(with.ratio()).isEqualTo(without.ratio());
    }

    @Test
    void recordsArePerMachineAndSide() {
        List<WorkoutInput> sessions = List.of(
                session("2026-11-01", "Bernal", on(1, "Cadeira flexora", Exercise.CADEIRA_FLEXORA, 40, 3, 10, false)),
                session("2026-11-03", "Bernal", on(2, "Mesa flexora", Exercise.CADEIRA_FLEXORA, 30, 3, 10, false)),
                session(
                        "2026-11-04",
                        "Bernal",
                        on(5, "Panturrilha em pé", Exercise.PANTURRILHA_EM_PE, 40, 1, 8, true),
                        on(5, "Panturrilha em pé", Exercise.PANTURRILHA_EM_PE, 60, 2, 12, false)),
                session(
                        "2026-11-05",
                        "Bulk",
                        on(3, "Supino reto com barra", Exercise.SUPINO_RETO_BARRA, 40, 3, 5, false)),
                session(
                        "2026-11-07",
                        "Bernal",
                        on(4, "Supino reto com barra", Exercise.SUPINO_RETO_BARRA, 50, 3, 5, false)));

        List<PersonalRecord> records =
                engine(MAN_OF_30, sessions, List.of(), List.of()).records(TODAY);

        assertThat(records)
                .filteredOn(r -> r.exercise() == Exercise.CADEIRA_FLEXORA)
                .extracting(PersonalRecord::machine)
                .containsExactlyInAnyOrder("Cadeira flexora", "Mesa flexora");
        assertThat(records)
                .filteredOn(r -> r.exercise() == Exercise.PANTURRILHA_EM_PE)
                .extracting(PersonalRecord::unilateral)
                .containsExactlyInAnyOrder(true, false);
        assertThat(records)
                .filteredOn(r -> r.exercise() == Exercise.SUPINO_RETO_BARRA)
                .singleElement()
                .satisfies(r -> {
                    assertThat(r.gym()).isNull();
                    assertThat(r.machine()).isNull();
                    assertThat(r.value()).isEqualTo(50.0);
                    assertThat(r.date()).isEqualTo(d("2026-11-07"));
                });
    }

    @Test
    void forcaAndHeaviestSetRecordsSkipWarmUps() {
        // The warm-up is marked as such even though it would estimate and weigh more: it must not count.
        SetInput warmup =
                new SetInput(Exercise.SUPINO_RETO_BARRA, 20, 40, 1, 5, 0, "Supino reto com barra", false, true);
        List<WorkoutInput> sessions =
                List.of(session("2026-12-05", "Bulk", warmup, set(Exercise.SUPINO_RETO_BARRA, 20, 10, 3, 8)));
        AttributeEngine engine = engine(MAN_OF_28, sessions, AT_62, List.of());

        assertThat(liftOf(engine.forca(TODAY), Exercise.SUPINO_RETO_BARRA).source())
                .contains(new SourceSet(30, 8, false));
        assertThat(engine.records(TODAY))
                .filteredOn(r -> r.exercise() == Exercise.SUPINO_RETO_BARRA)
                .extracting(PersonalRecord::value, PersonalRecord::reps)
                .containsExactly(tuple(30.0, 8));
    }

    @Test
    void recordIsTheHeaviestSetWithTiesBrokenByMoreReps() {
        List<WorkoutInput> sessions = List.of(
                session(
                        "2026-11-04",
                        "Bernal",
                        on(5, "Panturrilha em pé", Exercise.PANTURRILHA_EM_PE, 50, 3, 15, false),
                        on(5, "Panturrilha em pé", Exercise.PANTURRILHA_EM_PE, 60, 2, 10, false),
                        on(5, "Panturrilha em pé", Exercise.PANTURRILHA_EM_PE, 40, 1, 8, true)),
                session(
                        "2026-11-30",
                        "Bernal",
                        on(5, "Panturrilha em pé", Exercise.PANTURRILHA_EM_PE, 60, 2, 12, false),
                        on(6, "Panturrilha em pé 2", Exercise.PANTURRILHA_EM_PE, 90, 3, 10, false)),
                session(
                        "2026-12-02",
                        "Bernal",
                        on(5, "Panturrilha em pé", Exercise.PANTURRILHA_EM_PE, 60, 2, 11, false),
                        on(5, "Panturrilha em pé", Exercise.PANTURRILHA_EM_PE, 40, 1, 6, true)));

        List<PersonalRecord> records =
                engine(MAN_OF_30, sessions, List.of(), List.of()).records(TODAY);

        // 60 x 12 beats 60 x 10 and the lighter 50 x 15; 60 x 11 later does not beat it. The other machine and the
        // unilateral side keep their own records.
        assertThat(records)
                .filteredOn(r -> r.exercise() == Exercise.PANTURRILHA_EM_PE)
                .extracting(
                        PersonalRecord::kind,
                        PersonalRecord::machine,
                        PersonalRecord::unilateral,
                        PersonalRecord::value,
                        PersonalRecord::reps,
                        PersonalRecord::date)
                .containsExactlyInAnyOrder(
                        tuple(RecordKind.HEAVIEST_SET, "Panturrilha em pé", false, 60.0, 12, d("2026-11-30")),
                        tuple(RecordKind.HEAVIEST_SET, "Panturrilha em pé", true, 40.0, 8, d("2026-11-04")),
                        tuple(RecordKind.HEAVIEST_SET, "Panturrilha em pé 2", false, 90.0, 10, d("2026-11-30")));
    }

    @Test
    void progressionIsTheHeaviestLoadPerSessionPerMachineAndSide() {
        List<WorkoutInput> sessions = List.of(
                session(
                        "2026-11-04",
                        "Bernal",
                        on(5, "Panturrilha em pé", Exercise.PANTURRILHA_EM_PE, 50, 3, 15, false),
                        on(5, "Panturrilha em pé", Exercise.PANTURRILHA_EM_PE, 55, 2, 10, false),
                        on(5, "Panturrilha em pé", Exercise.PANTURRILHA_EM_PE, 30, 1, 8, true)),
                session(
                        "2026-11-30",
                        "Bernal",
                        on(5, "Panturrilha em pé", Exercise.PANTURRILHA_EM_PE, 60, 2, 12, false),
                        on(5, "Panturrilha em pé", Exercise.PANTURRILHA_EM_PE, 40, 1, 8, true),
                        on(6, "Panturrilha em pé 2", Exercise.PANTURRILHA_EM_PE, 90, 3, 10, false)));

        List<ExerciseProgression> progression =
                engine(MAN_OF_30, sessions, List.of(), List.of()).progression();

        assertThat(progression)
                .filteredOn(p -> p.exercise() == Exercise.PANTURRILHA_EM_PE)
                .extracting(
                        ExerciseProgression::machine,
                        ExerciseProgression::unilateral,
                        p -> p.points().stream().map(ProgressPoint::kg).toList())
                .containsExactlyInAnyOrder(
                        tuple("Panturrilha em pé", false, List.of(55.0, 60.0)),
                        tuple("Panturrilha em pé", true, List.of(30.0, 40.0)),
                        tuple("Panturrilha em pé 2", false, List.of(90.0)));
    }

    @Test
    void theMonthlySeriesHasTwelveMonthEndValuesPerAttribute() {
        List<Vo2Input> vo2 = List.of(new Vo2Input(d("2026-06-15"), 46, "lab"));
        AttributeEngine engine = engine(MAN_OF_30, List.of(), List.of(), vo2);

        MonthlySeries series = engine.monthlySeries(TODAY);

        assertThat(series.vigor()).hasSize(12);
        assertThat(series.forca()).hasSize(12);
        assertThat(series.resistencia()).hasSize(12);
        assertThat(series.sabedoria()).hasSize(12);
        assertThat(series.vigor()).containsOnly(Optional.empty());
        assertThat(series.forca()).containsOnly(Optional.empty());
        // Wisdom always has a level: no page is Iniciante IV.
        assertThat(series.sabedoria())
                .allSatisfy(level -> assertThat(level.orElseThrow().name()).isEqualTo("Iniciante IV"));
        // The window is Jan..Dec 2026. January to May have no measurement yet; June ends 15 days after it (inside the
        // 2 grace weeks): 46, position 69.3. July 31 is 6 whole weeks on, 4 beyond the grace: x 0.94, position 55.7.
        // December 7 is 25 weeks on: the 0.80 floor, position 34.2.
        assertThat(series.resistencia().subList(0, 5)).containsOnly(Optional.empty());
        assertThat(series.resistencia().get(5).orElseThrow().name()).isEqualTo("Experiente III");
        assertThat(series.resistencia().get(6).orElseThrow().name()).isEqualTo("Intermediário III");
        assertThat(series.resistencia().get(11).orElseThrow().name()).isEqualTo("Praticante III");
    }
}
