package com.lcs.daruma.character.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.assertj.core.api.Assertions.within;

import com.lcs.daruma.training.model.Exercise;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class EvolutionEngineTest {

    private static final LocalDate TODAY = LocalDate.parse("2026-12-07");
    private static final List<WeightInput> AT_62 = List.of(new WeightInput(LocalDate.parse("2026-11-01"), 62));

    private static LocalDate d(String date) {
        return LocalDate.parse(date);
    }

    private static WorkoutInput session(String day, String gym, SetInput... sets) {
        return new WorkoutInput("w-" + day + gym, d(day), gym, 60, 7, List.of(sets), d(day).atTime(12, 0));
    }

    private static WorkoutInput session(LocalDate day, SetInput... sets) {
        return session(day.toString(), "Bulk", sets);
    }

    /** A bilateral set with no base, on the exercise's own machine. */
    private static SetInput set(Exercise exercise, double kg, int sets, int reps) {
        return new SetInput(exercise, 0, kg, sets, reps);
    }

    private static SetInput warmup(Exercise exercise, double kg, int sets, int reps) {
        return new SetInput(exercise, 0, kg, sets, reps, 0, exercise.displayName(), false, true);
    }

    private static SetInput on(
            long machineId, String machine, Exercise exercise, double added, int sets, int reps, boolean unilateral) {
        return new SetInput(exercise, 0, added, sets, reps, machineId, machine, unilateral);
    }

    private static List<ExerciseEvolution> lines(List<WorkoutInput> sessions, List<WeightInput> weights) {
        return new EvolutionEngine(sessions, weights).lines(TODAY);
    }

    private static ExerciseEvolution only(List<WorkoutInput> sessions) {
        return lines(sessions, AT_62).stream()
                .filter(l -> !l.unilateral())
                .findFirst()
                .orElseThrow();
    }

    @Test
    void linesKeepTheProgressionOrder() {
        List<WorkoutInput> sessions = List.of(
                session(
                        "2026-11-01",
                        "Bernal",
                        on(7, "Panturrilha em pé", Exercise.PANTURRILHA_EM_PE, 60, 3, 8, false)),
                session("2026-11-02", "Bernal", on(2, "Mesa flexora", Exercise.CADEIRA_FLEXORA, 30, 3, 10, false)),
                session("2026-11-03", "Bernal", on(1, "Cadeira flexora", Exercise.CADEIRA_FLEXORA, 40, 3, 10, false)),
                session("2026-11-04", "Bulk", on(3, "Supino", Exercise.SUPINO_RETO_BARRA, 40, 3, 5, false)),
                session(
                        "2026-11-05",
                        "Bernal",
                        on(7, "Panturrilha em pé", Exercise.PANTURRILHA_EM_PE, 30, 1, 8, true)));

        assertThat(lines(sessions, AT_62))
                .extracting(ExerciseEvolution::exercise, ExerciseEvolution::machine, ExerciseEvolution::unilateral)
                .containsExactly(
                        tuple(Exercise.SUPINO_RETO_BARRA, null, false),
                        tuple(Exercise.CADEIRA_FLEXORA, "Cadeira flexora", false),
                        tuple(Exercise.CADEIRA_FLEXORA, "Mesa flexora", false),
                        tuple(Exercise.PANTURRILHA_EM_PE, "Panturrilha em pé", false),
                        tuple(Exercise.PANTURRILHA_EM_PE, "Panturrilha em pé", true));
    }

    @Test
    void linesArePerGymAndMachineExceptRulerLiftsAcrossGyms() {
        List<WorkoutInput> sessions = List.of(
                session(
                        "2026-11-01",
                        "Bulk",
                        on(3, "Supino reto com barra", Exercise.SUPINO_RETO_BARRA, 40, 3, 5, false)),
                session(
                        "2026-11-07",
                        "Bernal",
                        on(4, "Supino reto com barra", Exercise.SUPINO_RETO_BARRA, 50, 3, 5, false)),
                session("2026-11-01", "Bulk", on(8, "Leg press", Exercise.LEG_PRESS, 100, 3, 10, false)),
                session("2026-11-08", "Bernal", on(9, "Leg press", Exercise.LEG_PRESS, 200, 3, 10, false)));

        List<ExerciseEvolution> lines = lines(sessions, AT_62);

        assertThat(lines)
                .filteredOn(l -> l.exercise() == Exercise.SUPINO_RETO_BARRA)
                .singleElement()
                .satisfies(l -> {
                    assertThat(l.gym()).isNull();
                    assertThat(l.machine()).isNull();
                    assertThat(l.upToTen().points()).hasSize(2);
                });
        assertThat(lines)
                .filteredOn(l -> l.exercise() == Exercise.LEG_PRESS)
                .extracting(ExerciseEvolution::gym)
                .containsExactly("Bernal", "Bulk");
    }

    @Test
    void pointIsTheDaysBestEpleyEstimateAmongWorkingSets() {
        ExerciseEvolution line = only(List.of(
                session(
                        "2026-11-20",
                        "Bulk",
                        set(Exercise.SUPINO_RETO_BARRA, 30, 3, 10),
                        set(Exercise.SUPINO_RETO_BARRA, 32.5, 1, 6)),
                session("2026-11-27", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 32.5, 3, 6))));

        // 30 x 10 estimates 40 kg, 32,5 x 6 estimates 39 kg.
        assertThat(line.upToTen().points())
                .extracting(StrengthPoint::day, StrengthPoint::kg, StrengthPoint::reps)
                .containsExactly(tuple(d("2026-11-20"), 30.0, 10), tuple(d("2026-11-27"), 32.5, 6));
        assertThat(line.upToTen().points().get(0).estimateKg()).isCloseTo(40.0, within(1e-9));
        assertThat(line.upToTen().points().get(1).estimateKg()).isCloseTo(39.0, within(1e-9));
        assertThat(line.upToTen().points().get(1).lineKg()).isCloseTo(40.0, within(1e-9));
    }

    @Test
    void bandFollowsTheMarginFormulaAndOneRepHasNone() {
        ExerciseEvolution line = only(List.of(
                session("2026-11-20", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 30, 3, 10)),
                session("2026-11-27", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 30, 3, 3)),
                session("2026-12-04", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 45, 1, 1))));

        StrengthPoint ten = line.upToTen().points().get(0);
        // Spread at 10 reps: exp(3.129 - 2.761 / (1 + 10/30)) = 2.881 reps, so 30 kg at 7.119 and 12.881 reps.
        assertThat(ten.lowKg()).isCloseTo(37.119, within(1e-3));
        assertThat(ten.highKg()).isCloseTo(42.881, within(1e-3));
        assertThat(ten.margin()).isCloseTo(0.072, within(5e-4));
        assertThat(line.upToTen().points().get(1).margin()).isCloseTo(0.056, within(5e-4));
        StrengthPoint single = line.upToTen().points().get(2);
        assertThat(single.lowKg()).isEqualTo(45.0);
        assertThat(single.highKg()).isEqualTo(45.0);
        assertThat(single.estimateKg()).isEqualTo(45.0);
    }

    @Test
    void lineIsTheBestPointOfTheSessionAndThe59DaysBefore() {
        LocalDate first = d("2026-08-01");
        ExerciseEvolution line = only(List.of(
                session(first, set(Exercise.SUPINO_RETO_BARRA, 30, 3, 10)),
                session(first.plusDays(59), set(Exercise.SUPINO_RETO_BARRA, 25, 3, 6)),
                session(first.plusDays(60), set(Exercise.SUPINO_RETO_BARRA, 25, 3, 6))));

        assertThat(line.upToTen().points()).extracting(StrengthPoint::lineKg).containsExactly(40.0, 40.0, 30.0);
    }

    @Test
    void headlineIsTheBestPointOfTheLast60DaysWithItsChangeAndMargin() {
        ExerciseEvolution line = only(List.of(
                // Heavier than the headline but older than 60 days: it must not be the headline.
                session("2026-08-01", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 45, 3, 10)),
                session("2026-11-01", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 30, 3, 10)),
                session("2026-12-01", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 32.5, 3, 6))));

        StrengthView view = line.upToTen();
        assertThat(view.stale()).isFalse();
        assertThat(view.headline()).hasValueSatisfying(h -> {
            assertThat(h.day()).isEqualTo(d("2026-11-01"));
            assertThat(h.kg()).isEqualTo(30.0);
            assertThat(h.reps()).isEqualTo(10);
            assertThat(h.estimateKg()).isCloseTo(40.0, within(1e-9));
            assertThat(h.margin()).isCloseTo(0.072, within(5e-4));
        });
        assertThat(view.changeKg().getAsDouble()).isCloseTo(40 - 45 * (1 + 10 / 30.0), within(1e-9));

        // The window is today and the 59 days before: 60 days ago is out, 59 days ago is in.
        StrengthView edge = only(List.of(
                        session(TODAY.minusDays(60), set(Exercise.SUPINO_RETO_BARRA, 45, 3, 10)),
                        session(TODAY.minusDays(59), set(Exercise.SUPINO_RETO_BARRA, 30, 3, 10))))
                .upToTen();
        assertThat(edge.stale()).isFalse();
        assertThat(edge.headline()).hasValueSatisfying(h -> assertThat(h.day()).isEqualTo(TODAY.minusDays(59)));
    }

    @Test
    void staleHeadlineIsTheLastPointWithItsDate() {
        ExerciseEvolution line = only(List.of(
                session("2026-08-01", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 30, 3, 10)),
                session("2026-09-01", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 25, 3, 10))));

        assertThat(line.upToTen().stale()).isTrue();
        assertThat(line.upToTen().headline())
                .hasValueSatisfying(h -> assertThat(h.day()).isEqualTo(d("2026-09-01")));
    }

    @Test
    void warmUpsNeverCount() {
        ExerciseEvolution line = only(List.of(
                session("2026-11-20", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 20, 3, 10)),
                session(
                        "2026-12-01",
                        "Bulk",
                        warmup(Exercise.SUPINO_RETO_BARRA, 50, 1, 5),
                        set(Exercise.SUPINO_RETO_BARRA, 30, 3, 10))));

        assertThat(line.upToTen().points()).extracting(StrengthPoint::kg).containsExactly(20.0, 30.0);
        assertThat(line.upToTen().points()).extracting(StrengthPoint::lineKg).allMatch(v -> v <= 40.0 + 1e-9);
        assertThat(line.upToTen().headline().orElseThrow().kg()).isEqualTo(30.0);
        assertThat(line.upToTen().changeKg().getAsDouble()).isCloseTo(40 - 20 * (1 + 10 / 30.0), within(1e-9));
        assertThat(line.records()).extracting(RepRecord::kg).doesNotContain(50.0);
    }

    @Test
    void allViewIncludesSetsOfAnyReps() {
        ExerciseEvolution line = only(List.of(session(
                "2026-12-01",
                "Bulk",
                set(Exercise.SUPINO_RETO_BARRA, 20, 2, 15),
                set(Exercise.SUPINO_RETO_BARRA, 22, 3, 8))));

        assertThat(line.all().points())
                .extracting(StrengthPoint::kg, StrengthPoint::reps)
                .containsExactly(tuple(20.0, 15));
        assertThat(line.all().hiddenSets()).isZero();
        assertThat(line.upToTen().points())
                .extracting(StrengthPoint::kg, StrengthPoint::reps)
                .containsExactly(tuple(22.0, 8));
    }

    @Test
    void upToTenLeavesOutSetsAboveTenAndCountsThem() {
        ExerciseEvolution line = only(List.of(session(
                "2026-12-01",
                "Bulk",
                set(Exercise.SUPINO_RETO_BARRA, 20, 3, 12),
                set(Exercise.SUPINO_RETO_BARRA, 15, 1, 15),
                set(Exercise.SUPINO_RETO_BARRA, 22, 3, 8),
                set(Exercise.SUPINO_RETO_BARRA, 22, 1, 10))));

        assertThat(line.upToTen().hiddenSets()).isEqualTo(4);
        assertThat(line.upToTen().points()).extracting(StrengthPoint::reps).containsExactly(10);
    }

    @Test
    void lineWithOnlySetsAboveTenHasNoUpToTenPoints() {
        ExerciseEvolution line =
                only(List.of(session("2026-12-01", "Bulk", set(Exercise.PANTURRILHA_EM_PE, 60, 3, 12))));

        assertThat(line.upToTen().points()).isEmpty();
        assertThat(line.upToTen().headline()).isEmpty();
        assertThat(line.upToTen().hiddenSets()).isEqualTo(3);
        assertThat(line.all().points()).hasSize(1);
    }

    @Test
    void bodyweightSetAddsTheBodyweightOnTheSessionDay() {
        List<WeightInput> weights = List.of(new WeightInput(d("2026-11-01"), 62), new WeightInput(d("2026-12-10"), 70));
        ExerciseEvolution line = lines(
                        List.of(session("2026-12-03", "Bulk", set(Exercise.BARRA_FIXA, 5, 3, 8))), weights)
                .getFirst();

        StrengthPoint point = line.upToTen().points().getFirst();
        assertThat(line.bodyweightMissing()).isFalse();
        assertThat(point.estimateKg()).isCloseTo(67 * (1 + 8 / 30.0), within(1e-9));
        assertThat(point.kg()).isEqualTo(5.0);
        assertThat(point.bodyweightKg().getAsDouble()).isEqualTo(62.0);
    }

    @Test
    void bodyweightBeforeTheFirstWeighInUsesTheFirstWeight() {
        List<WeightInput> weights = List.of(new WeightInput(d("2026-12-01"), 64), new WeightInput(d("2026-12-05"), 70));
        ExerciseEvolution line = lines(
                        List.of(session("2026-11-20", "Bulk", set(Exercise.BARRA_FIXA, 0, 3, 8))), weights)
                .getFirst();

        StrengthPoint point = line.upToTen().points().getFirst();
        assertThat(point.bodyweightKg().getAsDouble()).isEqualTo(64.0);
        assertThat(point.estimateKg()).isCloseTo(64 * (1 + 8 / 30.0), within(1e-9));
    }

    @Test
    void bodyweightLineWithoutWeightIsMissing() {
        ExerciseEvolution line = lines(
                        List.of(session("2026-12-03", "Bulk", set(Exercise.BARRA_FIXA, 5, 3, 8))), List.of())
                .getFirst();

        assertThat(line.bodyweightMissing()).isTrue();
        assertThat(line.upToTen().points()).isEmpty();
        assertThat(line.all().points()).isEmpty();
    }

    @Test
    void recordTableKeepsTheHeaviestPerRepsWithoutDominatedRows() {
        ExerciseEvolution line = only(List.of(
                session(
                        "2026-11-01",
                        "Bulk",
                        set(Exercise.SUPINO_RETO_BARRA, 40, 1, 5),
                        set(Exercise.SUPINO_RETO_BARRA, 35, 1, 10)),
                session(
                        "2026-11-08",
                        "Bulk",
                        set(Exercise.SUPINO_RETO_BARRA, 40, 1, 8),
                        set(Exercise.SUPINO_RETO_BARRA, 30, 1, 9),
                        set(Exercise.SUPINO_RETO_BARRA, 35, 1, 10))));

        assertThat(line.records())
                .extracting(RepRecord::reps, RepRecord::kg, RepRecord::day)
                .containsExactly(tuple(8, 40.0, d("2026-11-08")), tuple(10, 35.0, d("2026-11-01")));
    }

    @Test
    void bodyweightRecordsCarryTheAddedLoad() {
        ExerciseEvolution line = lines(
                        List.of(session(
                                "2026-12-03",
                                "Bulk",
                                set(Exercise.BARRA_FIXA, 5, 2, 8),
                                set(Exercise.BARRA_FIXA, 0, 1, 10))),
                        AT_62)
                .getFirst();

        assertThat(line.records())
                .extracting(RepRecord::reps, RepRecord::kg)
                .containsExactly(tuple(8, 5.0), tuple(10, 0.0));
    }

    @Test
    void recentRecordsAreTheFiveNewest() {
        List<WorkoutInput> sessions = List.of(
                session("2026-11-01", "Bulk", set(Exercise.AGACHAMENTO_LIVRE, 60, 3, 5)),
                session("2026-11-02", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 40, 3, 5)),
                session("2026-11-03", "Bulk", set(Exercise.LEVANTAMENTO_TERRA, 80, 3, 5)),
                session("2026-11-04", "Bulk", set(Exercise.DESENVOLVIMENTO_BARRA, 30, 3, 5)),
                session("2026-11-05", "Bulk", set(Exercise.REMADA_CURVADA_BARRA, 40, 3, 5)),
                session("2026-11-06", "Bulk", set(Exercise.LEG_PRESS, 100, 3, 10)));

        List<RecentRecord> recent = EvolutionEngine.recentRecords(lines(sessions, AT_62));

        assertThat(recent)
                .extracting(r -> r.line().exercise(), r -> r.record().day())
                .containsExactly(
                        tuple(Exercise.LEG_PRESS, d("2026-11-06")),
                        tuple(Exercise.REMADA_CURVADA_BARRA, d("2026-11-05")),
                        tuple(Exercise.DESENVOLVIMENTO_BARRA, d("2026-11-04")),
                        tuple(Exercise.LEVANTAMENTO_TERRA, d("2026-11-03")),
                        tuple(Exercise.SUPINO_RETO_BARRA, d("2026-11-02")));
    }

    @Test
    void singlePointHasNoChange() {
        ExerciseEvolution line =
                only(List.of(session("2026-12-01", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 30, 3, 10))));

        assertThat(line.upToTen().changeKg()).isEmpty();
        assertThat(line.upToTen().headline()).isPresent();
    }

    @Test
    void onlyWarmUpSessionAddsNoPoint() {
        ExerciseEvolution line = only(List.of(
                session("2026-11-20", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 30, 3, 10)),
                session("2026-12-01", "Bulk", warmup(Exercise.SUPINO_RETO_BARRA, 20, 2, 12))));

        assertThat(line.all().points()).extracting(StrengthPoint::day).containsExactly(d("2026-11-20"));
        assertThat(line.records()).extracting(RepRecord::day).containsOnly(d("2026-11-20"));
    }

    @Test
    void bandAbove30RepsUsesTheSameFormula() {
        ExerciseEvolution line =
                only(List.of(session("2026-12-01", "Bulk", set(Exercise.SUPINO_RETO_BARRA, 15, 1, 40))));

        // sd(40) = exp(3.129 - 2.761 / (1 + 40/30)) = 7.0: the band runs from 15 x 33 reps to 15 x 47 reps.
        StrengthPoint point = line.all().points().getFirst();
        assertThat(point.estimateKg()).isCloseTo(35.0, within(1e-9));
        assertThat(point.lowKg()).isCloseTo(31.5007, within(1e-3));
        assertThat(point.highKg()).isCloseTo(38.4993, within(1e-3));
        assertThat(point.margin()).isCloseTo(0.1000, within(5e-4));
    }
}
