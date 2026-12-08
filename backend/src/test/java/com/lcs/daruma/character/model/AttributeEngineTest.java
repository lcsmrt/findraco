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
import java.util.OptionalDouble;
import org.junit.jupiter.api.Test;

class AttributeEngineTest {

    private static final Rules RULES = Rules.CURRENT;
    private static final LocalDate TODAY = LocalDate.parse("2026-12-07");
    private static final ProfileInput MAN_OF_30 = new ProfileInput(LocalDate.parse("1996-01-01"), Sex.M);

    private static LocalDate d(String date) {
        return LocalDate.parse(date);
    }

    private static WorkoutInput session(String day, String gym, SetInput... sets) {
        return new WorkoutInput("w-" + day + gym, d(day), gym, 60, 7, List.of(sets));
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
    void vigorIsMeanPointsTimesOneHundredOverThreeWithItsTier() {
        // 7 identical 8 h nights at 03:00: the first three have no regularity data (2 points), the last four have it
        // (3).
        Vigor vigor = withNights(identicalNights(7)).vigor(TODAY);

        assertThat(vigor.nights()).isEqualTo(7);
        assertThat(vigor.value().getAsDouble()).isCloseTo(18.0 / 7 * 100 / 3, within(1e-9));
        assertThat(vigor.tier().orElseThrow().name()).isEqualTo("Ótimo");
        assertThat(vigor.tier().orElseThrow().nextName()).isEqualTo("Excelente");
        assertThat(vigor.tier().orElseThrow().progressPercent())
                .isCloseTo((18.0 / 7 * 100 / 3 - 75) / 15 * 100, within(1e-9));
    }

    @Test
    void vigorHasNoValueUnderSevenNights() {
        Vigor vigor = withNights(identicalNights(6)).vigor(TODAY);

        assertThat(vigor.value()).isEmpty();
        assertThat(vigor.tier()).isEmpty();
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
    void ratioIsTheSetEstimateOverBodyweightAgainstTheSexStandard() {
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

        // 25 x (1 + 10/30) / 62 = 0.5376: Iniciante (0.50) for a man, Novato (0.50 to 0.75) for a woman.
        assertThat(man.ratio().getAsDouble()).isCloseTo(25 * (1 + 10 / 30.0) / 62, within(1e-9));
        assertThat(man.tier().orElseThrow().name()).isEqualTo("Iniciante");
        assertThat(man.source()).contains(new SourceSet(25, 10, false));
        assertThat(man.needsShortSet()).isFalse();
        assertThat(woman.ratio()).isEqualTo(man.ratio());
        assertThat(woman.tier().orElseThrow().name()).isEqualTo("Novato");
    }

    @Test
    void rowAndPullUpRankAgainstTheirStandardsWithBodyweightInThePullUp() {
        List<WorkoutInput> sessions = List.of(session(
                "2026-12-05",
                "Bulk",
                set(Exercise.REMADA_CURVADA_BARRA, 20, 20, 3, 8),
                set(Exercise.BARRA_FIXA, 0, 0, 3, 8)));

        Forca forca = engine(MAN_OF_28, sessions, AT_62, List.of()).forca(TODAY);

        LiftResult row = liftOf(forca, Exercise.REMADA_CURVADA_BARRA);
        LiftResult pullUp = liftOf(forca, Exercise.BARRA_FIXA);
        // Row 40 x (1 + 8/30) / 62 = 0.817: Novato (0.75 to 1.00).
        assertThat(row.ratio().getAsDouble()).isCloseTo(40 * (1 + 8 / 30.0) / 62, within(1e-9));
        assertThat(row.tier().orElseThrow().name()).isEqualTo("Novato");
        // Pull-up (62 + 0) x (1 + 8/30) / 62 = 1.267: Novato (1.20 to 1.45); its set is the added load on the body.
        assertThat(pullUp.ratio().getAsDouble()).isCloseTo(1 + 8 / 30.0, within(1e-9));
        assertThat(pullUp.tier().orElseThrow().name()).isEqualTo("Novato");
        assertThat(pullUp.source()).contains(new SourceSet(0, 8, true));
    }

    @Test
    void aBetterRulerSetMovesTheLiftTowardTheNextTier() {
        List<WorkoutInput> sessions = List.of(
                session("2026-11-20", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 5, 3, 10)),
                session("2026-12-05", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 7.5, 3, 10)));
        AttributeEngine engine = engine(MAN_OF_28, sessions, AT_62, List.of());

        Tier before = engine.forca(d("2026-11-21")).lifts().getFirst().tier().orElseThrow();
        Tier after = engine.forca(TODAY).lifts().getFirst().tier().orElseThrow();

        assertThat(after.name()).isEqualTo(before.name()).isEqualTo("Iniciante");
        assertThat(before.progressPercent()).isCloseTo((25 * (4 / 3.0) / 62 - 0.50) / 0.25 * 100, within(1e-9));
        assertThat(after.progressPercent()).isCloseTo((27.5 * (4 / 3.0) / 62 - 0.50) / 0.25 * 100, within(1e-9));
        assertThat(after.progressPercent()).isGreaterThan(before.progressPercent());
    }

    @Test
    void liftWithOnlySetsAboveTenRepsHasNoTierAndAsksForAShortSet() {
        List<WorkoutInput> sessions =
                List.of(session("2026-12-05", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 10, 3, 12)));

        Forca forca = engine(MAN_OF_28, sessions, AT_62, List.of()).forca(TODAY);

        LiftResult bench = forca.lifts().getFirst();
        assertThat(bench.exercise()).isEqualTo(Exercise.SUPINO_RETO_BARRA);
        assertThat(bench.needsShortSet()).isTrue();
        assertThat(bench.source()).isEmpty();
        assertThat(bench.ratio()).isEmpty();
        assertThat(bench.tier()).isEmpty();
        assertThat(bench.lastSetOn()).isEqualTo(d("2026-12-05"));
        assertThat(forca.overall()).isEmpty();
    }

    @Test
    void epleyGivesSeventyForSixtyByFiveTheLoadForOneRepAndNothingAboveTwelve() {
        assertThat(AttributeEngine.epley(60, 5, 12).getAsDouble()).isCloseTo(70.0, within(1e-9));
        assertThat(AttributeEngine.epley(100, 1, 12).getAsDouble()).isEqualTo(100.0);
        assertThat(AttributeEngine.epley(40, 13, 12)).isEmpty();
        assertThat(AttributeEngine.epley(40, 12, 12)).isPresent();
    }

    @Test
    void benchSixtyByFiveAtEightyKgIsNovatoAndAQuarterWayToIntermediario() {
        AttributeEngine engine = engine(
                MAN_OF_30,
                List.of(session("2026-12-05", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 40, 3, 5))),
                List.of(new WeightInput(d("2026-11-01"), 80)),
                List.of());

        Forca forca = engine.forca(TODAY);

        LiftResult bench = forca.lifts().getFirst();
        assertThat(bench.source()).contains(new SourceSet(60, 5, false));
        assertThat(bench.ratio().getAsDouble()).isCloseTo(0.875, within(1e-9));
        assertThat(bench.tier().orElseThrow().name()).isEqualTo("Novato");
        assertThat(bench.tier().orElseThrow().nextName()).isEqualTo("Intermediário");
        assertThat(bench.tier().orElseThrow().progressPercent()).isCloseTo(25.0, within(1e-9));
    }

    @Test
    void aHeavyLegPressChangesNoForcaTierAndAboveFortyAddsOnePercentPerYear() {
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
        assertThat(withLegPress.overall()).isEqualTo(young.overall());
        assertThat(older.lifts().getFirst().ratio().getAsDouble()).isCloseTo(0.875 * 1.10, within(1e-9));
    }

    @Test
    void withoutBodyweightBirthDateOrSexForcaShowsTheSetWithoutTier() {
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
            assertThat(forca.lifts().getFirst().tier()).isEmpty();
            assertThat(forca.overall()).isEmpty();
        }
    }

    @Test
    void resistenciaRanksByTheCooperBandOfAgeAndSex() {
        // Man of 30 (band 30-39: 40.5 / 44.0 / 48.3 / 54.0): 46 is Bom.
        Resistencia man = engine(MAN_OF_30, List.of(), List.of(), List.of(new Vo2Input(TODAY, 46, "lab")))
                .resistencia(TODAY);
        // Woman of 25 (band 20-29: 36.1 / 39.5 / 43.9 / 49.6): 40 is Bom, 36 is Fraco.
        ProfileInput woman = new ProfileInput(d("2001-06-01"), Sex.F);
        Resistencia bom = engine(woman, List.of(), List.of(), List.of(new Vo2Input(TODAY, 40, "watch")))
                .resistencia(TODAY);
        Resistencia fraco = engine(woman, List.of(), List.of(), List.of(new Vo2Input(TODAY, 36, "watch")))
                .resistencia(TODAY);
        // Man of 45 (band 40-49: 38.5 / 42.4 / 46.4 / 52.5): 46 is Bom, one tier up from the 30s' band of 48.3.
        Resistencia older = engine(
                        new ProfileInput(d("1981-01-01"), Sex.M),
                        List.of(),
                        List.of(),
                        List.of(new Vo2Input(TODAY, 47, "lab")))
                .resistencia(TODAY);

        assertThat(man.tier().orElseThrow().name()).isEqualTo("Bom");
        assertThat(man.source()).isEqualTo("lab");
        assertThat(bom.tier().orElseThrow().name()).isEqualTo("Bom");
        assertThat(fraco.tier().orElseThrow().name()).isEqualTo("Fraco");
        assertThat(older.tier().orElseThrow().name()).isEqualTo("Excelente");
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
                new ReadingInput("a", d("2026-12-01"), 1, 60),
                new ReadingInput("b", d("2026-12-02"), 1, 40),
                new ReadingInput("c", d("2026-12-02"), 2, 30));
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
    void everyTieredAttributeCarriesTheNextTierProgressAndTheChangeAgainstThirtyDaysBefore() {
        List<WeightInput> weight = List.of(new WeightInput(d("2026-01-01"), 80));
        List<WorkoutInput> sessions = List.of(
                session("2026-11-01", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 40, 3, 5)),
                session("2026-12-05", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 50, 3, 5)));
        AttributeEngine engine = engine(MAN_OF_30, sessions, weight, List.of());

        Tier now = engine.forca(TODAY).tier().orElseThrow();
        AttributeChanges changes = engine.changes(TODAY);

        // Ratio 70 * (1 + 5/30) / 80 = 1.0208 sits 54.17% of the way from Novato (0.75) to Intermediário (1.25).
        assertThat(now.name()).isEqualTo("Novato");
        assertThat(now.nextName()).isEqualTo("Intermediário");
        assertThat(now.progressPercent()).isCloseTo((70 * (1 + 5 / 30.0) / 80 - 0.75) / 0.5 * 100, within(1e-9));
        // Position = tier index + fraction: 2.25 a month ago (ratio .875), now e1RM 81.67 (ratio 1.0208) -> 2.5417.
        assertThat(changes.forca().getAsDouble()).isCloseTo((70 * (1 + 5 / 30.0) / 80 - 0.875) / 0.5, within(1e-9));
        assertThat(changes.vigor()).isEmpty();
        assertThat(changes.resistencia()).isEmpty();
    }

    @Test
    void vigorAndResistenciaChangeAgainstThirtyDaysBefore() {
        // Vigor: week A (7 good-timed 8 h nights, 18 points) before 11-07; week B of 5 h nights (11 points) after.
        List<SleepNight> nights = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            nights.add(NightFixtures.nightAround(d("2026-10-31").plusDays(i).toString(), "03:00", 480));
            nights.add(NightFixtures.nightAround(d("2026-11-30").plusDays(i).toString(), "03:00", 300));
        }
        AttributeChanges vigorChange = withNights(nights).changes(TODAY);

        assertThat(vigorChange.vigor().getAsDouble())
                .isCloseTo((18 + 11) / 14.0 * 100 / 3 - 18 / 7.0 * 100 / 3, within(1e-9));
        // Resistência: 50 measured 10-01 decays 1.5% a week after 2 grace weeks: 0.955 on 11-07, 0.895 on 12-07.
        List<Vo2Input> vo2 = List.of(new Vo2Input(d("2026-10-01"), 50, "lab"));

        assertThat(engine(MAN_OF_30, List.of(), List.of(), vo2)
                        .changes(TODAY)
                        .resistencia()
                        .getAsDouble())
                .isCloseTo(50 * (0.895 - 0.955), within(1e-9));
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
                new ReadingInput("a", d("2026-12-01"), 1, 20),
                new ReadingInput("b", d("2026-12-01"), 1, 15),
                new ReadingInput("c", d("2026-12-03"), 1, 30));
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
        assertThat(series.vigor()).containsOnly(OptionalDouble.empty());
        assertThat(series.forca()).containsOnly(OptionalDouble.empty());
        // The window is Jan..Dec 2026. January to May have no measurement yet; June ends 15 days after it (inside the
        // 2 grace weeks): 46. July 31 is 6 whole weeks on, 4 beyond the grace: x 0.94. December 7 is 25 weeks on:
        // the 0.80 floor.
        assertThat(series.resistencia().subList(0, 5)).containsOnly(OptionalDouble.empty());
        assertThat(series.resistencia().get(5).getAsDouble()).isCloseTo(46.0, within(1e-9));
        assertThat(series.resistencia().get(6).getAsDouble()).isCloseTo(46 * 0.94, within(1e-9));
        assertThat(series.resistencia().get(11).getAsDouble()).isCloseTo(46 * 0.80, within(1e-9));
    }
}
