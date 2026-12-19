package com.lcs.daruma.training.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.character.model.Rules;
import com.lcs.daruma.character.model.SetInput;
import com.lcs.daruma.character.model.WorkoutInput;
import com.lcs.daruma.training.model.PrefillPlanner.ExercisePlan;
import com.lcs.daruma.training.model.PrefillPlanner.Kind;
import com.lcs.daruma.training.model.PrefillPlanner.Prefill;
import com.lcs.daruma.training.model.PrefillPlanner.PrefillSet;
import com.lcs.daruma.training.model.PrefillPlanner.RoutineSuggestion;
import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PrefillPlannerTest {

    private static final long BERNAL = 1;
    private static final long BULK = 2;

    private static Machine machine(long id, long gymId, Exercise exercise, String name) {
        return machine(id, gymId, exercise, name, 0);
    }

    private static Machine machine(long id, long gymId, Exercise exercise, String name, double baseKg) {
        return new Machine(id, gymId, gymId == BERNAL ? "Bernal Espaço Fitness" : "Bulk Fit", exercise, name, baseKg);
    }

    private static SetInput set(Machine machine, double added, int sets, int reps, boolean unilateral) {
        return new SetInput(
                machine.exercise(), machine.baseKg(), added, sets, reps, machine.id(), machine.name(), unilateral);
    }

    private static WorkoutInput session(String day, Machine at, SetInput... sets) {
        return new WorkoutInput(
                "w-" + day + at.id(),
                LocalDate.parse(day),
                at.gym(),
                60,
                7,
                List.of(sets),
                LocalDate.parse(day).atTime(12, 0));
    }

    private static List<ExercisePlan> plan(
            long gymId, List<Machine> machines, List<WorkoutInput> history, List<Equivalence> equivalences) {
        return PrefillPlanner.plan(gymId, machines, history, equivalences, Map.of(), Optional.empty(), Rules.CURRENT);
    }

    private static ExercisePlan planOf(List<ExercisePlan> plans, Exercise exercise) {
        return plans.stream().filter(p -> p.exercise() == exercise).findFirst().orElseThrow();
    }

    private static Prefill prefillOf(ExercisePlan plan, Machine machine) {
        return plan.machines().stream()
                .filter(m -> m.machine().id() == machine.id())
                .findFirst()
                .orElseThrow()
                .prefill();
    }

    @Test
    void ownMachinePrefillsTheLastSessionSets() {
        Machine flexora = machine(10, BERNAL, Exercise.CADEIRA_FLEXORA, "Cadeira flexora");
        List<WorkoutInput> history = List.of(
                session("2026-11-01", flexora, set(flexora, 40, 3, 10, false)),
                session("2026-11-08", flexora, set(flexora, 42.5, 2, 10, false), set(flexora, 20, 1, 8, true)));

        Prefill prefill = prefillOf(
                planOf(plan(BERNAL, List.of(flexora), history, List.of()), Exercise.CADEIRA_FLEXORA), flexora);

        assertThat(prefill.kind()).isEqualTo(Kind.OWN);
        assertThat(prefill.sets())
                .containsExactly(
                        new PrefillSet(42.5, 10, false),
                        new PrefillSet(42.5, 10, false),
                        new PrefillSet(20.0, 8, true));
    }

    @Test
    void prefillLeavesWarmUpsOut() {
        Machine flexora = machine(10, BERNAL, Exercise.CADEIRA_FLEXORA, "Cadeira flexora");
        SetInput warmup = new SetInput(Exercise.CADEIRA_FLEXORA, 0, 10, 1, 15, 10, "Cadeira flexora", false, true);
        List<WorkoutInput> history = List.of(
                session("2026-11-01", flexora, warmup, set(flexora, 40, 2, 10, false)),
                session("2026-11-08", flexora, warmup));

        Prefill prefill = prefillOf(
                planOf(plan(BERNAL, List.of(flexora), history, List.of()), Exercise.CADEIRA_FLEXORA), flexora);

        assertThat(prefill.kind()).isEqualTo(Kind.OWN);
        assertThat(prefill.sets()).containsExactly(new PrefillSet(40.0, 10, false), new PrefillSet(40.0, 10, false));
    }

    @Test
    void defaultMachineIsTheLastUsedInThatGym() {
        Machine cadeira = machine(10, BERNAL, Exercise.CADEIRA_FLEXORA, "Cadeira flexora");
        Machine mesa = machine(11, BERNAL, Exercise.CADEIRA_FLEXORA, "Mesa flexora");
        Machine elsewhere = machine(20, BULK, Exercise.CADEIRA_FLEXORA, "Cadeira flexora");
        List<WorkoutInput> history = List.of(
                session("2026-11-08", cadeira, set(cadeira, 40, 3, 10, false)),
                session("2026-11-09", mesa, set(mesa, 30, 3, 10, false)),
                session("2026-11-10", elsewhere, set(elsewhere, 35, 3, 10, false)));

        ExercisePlan plan =
                planOf(plan(BERNAL, List.of(cadeira, mesa, elsewhere), history, List.of()), Exercise.CADEIRA_FLEXORA);

        assertThat(plan.machines()).extracting(m -> m.machine().id()).containsExactly(10L, 11L);
        assertThat(plan.defaultMachineId()).isEqualTo(11L);
    }

    @Test
    void chainConvertsAndRoundsDownToTwoAndAHalf() {
        Machine bernal = machine(30, BERNAL, Exercise.CADEIRA_EXTENSORA, "Cadeira extensora", 5);
        Machine bulk = machine(31, BULK, Exercise.CADEIRA_EXTENSORA, "Cadeira extensora", 4);
        // Totals on the source: 27.5 x1 and 20 x2 (base 5 plus 22.5 and 15); the equivalence is 20 kg total = 15 kg
        // total.
        List<WorkoutInput> history =
                List.of(session("2026-11-08", bernal, set(bernal, 22.5, 1, 10, false), set(bernal, 15, 2, 12, false)));
        List<Equivalence> equivalences = List.of(new Equivalence(30, 20, 10, 31, 15, 10));

        Prefill prefill = prefillOf(
                planOf(plan(BULK, List.of(bernal, bulk), history, equivalences), Exercise.CADEIRA_EXTENSORA), bulk);

        assertThat(prefill.kind()).isEqualTo(Kind.CHAIN);
        assertThat(prefill.sets())
                .containsExactly(
                        // 27.5 x 0.75 = 20.625 total, less the base 4 = 16.625 added, down to 15 (rounding the total
                        // would give 16)
                        new PrefillSet(15.0, 10, false),
                        // 20 x 0.75 = 15 total, less the base 4 = 11 added, down to 10
                        new PrefillSet(10.0, 12, false),
                        new PrefillSet(10.0, 12, false));
    }

    @Test
    void dumbbellCarriesTheLastLoadFromAnyMachine() {
        Machine bernal = machine(40, BERNAL, Exercise.ROSCA_MARTELO, "Rosca martelo");
        Machine bulk = machine(41, BULK, Exercise.ROSCA_MARTELO, "Rosca martelo");
        List<WorkoutInput> history = List.of(
                session("2026-11-01", bernal, set(bernal, 10, 3, 12, false)),
                session("2026-11-08", bernal, set(bernal, 14, 2, 10, false)));

        Prefill prefill =
                prefillOf(planOf(plan(BULK, List.of(bernal, bulk), history, List.of()), Exercise.ROSCA_MARTELO), bulk);

        assertThat(prefill.kind()).isEqualTo(Kind.CARRY);
        assertThat(prefill.sets()).containsExactly(new PrefillSet(14.0, 10, false), new PrefillSet(14.0, 10, false));
    }

    @Test
    void noChainLeavesLoadEmptyWithTheLastTimeHint() {
        Machine bernal = machine(50, BERNAL, Exercise.CADEIRA_FLEXORA, "Cadeira flexora");
        Machine bulk = machine(51, BULK, Exercise.CADEIRA_FLEXORA, "Flexora");
        List<WorkoutInput> history = List.of(session("2026-11-08", bernal, set(bernal, 40, 3, 10, false)));

        List<ExercisePlan> plans = plan(BULK, List.of(bernal, bulk), history, List.of());
        ExercisePlan plan = planOf(plans, Exercise.CADEIRA_FLEXORA);
        Prefill prefill = prefillOf(plan, bulk);

        assertThat(prefill.kind()).isEqualTo(Kind.HINT);
        assertThat(prefill.sets())
                .isNotEmpty()
                .allSatisfy(row -> assertThat(row.addedKg()).isNull());
        assertThat(prefill.hint()).isEqualTo("Última vez: 40 kg em Cadeira flexora (Bernal Espaço Fitness)");
        assertThat(plan.newMachine().kind()).isEqualTo(Kind.HINT);
        assertThat(planOf(plans, Exercise.LEG_PRESS).newMachine().kind()).isEqualTo(Kind.NONE);
    }

    private static Map<String, List<RoutineEntry>> routines() {
        Map<String, List<RoutineEntry>> routines = new LinkedHashMap<>();
        routines.put(
                "A",
                List.of(
                        new RoutineEntry("Puxada frontal", 3, 10),
                        new RoutineEntry("Cadeira flexora", 3, 10),
                        new RoutineEntry("Cadeira extensora", 3, 10)));
        routines.put("B", List.of(new RoutineEntry("PUXADA_FRONTAL", 3, 12), new RoutineEntry("Leg press", 3, 10)));
        routines.put(
                "C", List.of(new RoutineEntry("Remada baixa", 3, 10), new RoutineEntry("Exercício inventado", 3, 8)));
        return routines;
    }

    @Test
    void suggestionsOnlyForRoutinesThatListTheExercise() {
        Machine puxada = machine(60, BERNAL, Exercise.PUXADA_FRONTAL, "Puxada frontal");
        List<WorkoutInput> history = List.of(session("2026-11-08", puxada, set(puxada, 30, 3, 10, false)));

        Prefill prefill = prefillOf(
                planOf(
                        PrefillPlanner.plan(
                                BERNAL,
                                List.of(puxada),
                                history,
                                List.of(),
                                routines(),
                                Optional.empty(),
                                Rules.CURRENT),
                        Exercise.PUXADA_FRONTAL),
                puxada);

        // The prefill's own rows stay the last session; each routine that lists it proposes from its own target.
        assertThat(prefill.sets()).containsExactlyElementsOf(Collections.nCopies(3, new PrefillSet(30.0, 10, false)));
        assertThat(prefill.suggestions())
                .containsExactly(
                        new RoutineSuggestion(
                                "A",
                                Collections.nCopies(3, new PrefillSet(32.5, 10, false)),
                                "Bateu 3×10 com 30 kg: sobe para 32,5 kg"),
                        new RoutineSuggestion(
                                "B",
                                Collections.nCopies(3, new PrefillSet(30.0, 10, false)),
                                "Mantém 30 kg e busca 12 repetições"));
    }

    @Test
    void chainHintAndNonePrefillsCarryNoSuggestion() {
        Machine extensoraBernal = machine(70, BERNAL, Exercise.CADEIRA_EXTENSORA, "Cadeira extensora", 5);
        Machine extensoraBulk = machine(71, BULK, Exercise.CADEIRA_EXTENSORA, "Cadeira extensora", 4);
        Machine flexoraBernal = machine(72, BERNAL, Exercise.CADEIRA_FLEXORA, "Cadeira flexora");
        Machine flexoraBulk = machine(73, BULK, Exercise.CADEIRA_FLEXORA, "Flexora");
        Machine legPress = machine(74, BULK, Exercise.LEG_PRESS, "Leg press");
        List<WorkoutInput> history = List.of(
                session("2026-11-08", extensoraBernal, set(extensoraBernal, 15, 3, 10, false)),
                session("2026-11-08", flexoraBernal, set(flexoraBernal, 40, 3, 10, false)));
        List<Equivalence> equivalences = List.of(new Equivalence(70, 20, 10, 71, 15, 10));

        List<ExercisePlan> plans = PrefillPlanner.plan(
                BULK,
                List.of(extensoraBernal, extensoraBulk, flexoraBernal, flexoraBulk, legPress),
                history,
                equivalences,
                routines(),
                Optional.empty(),
                Rules.CURRENT);

        Prefill chain = prefillOf(planOf(plans, Exercise.CADEIRA_EXTENSORA), extensoraBulk);
        Prefill hint = prefillOf(planOf(plans, Exercise.CADEIRA_FLEXORA), flexoraBulk);
        Prefill none = prefillOf(planOf(plans, Exercise.LEG_PRESS), legPress);
        assertThat(chain.kind()).isEqualTo(Kind.CHAIN);
        assertThat(hint.kind()).isEqualTo(Kind.HINT);
        assertThat(none.kind()).isEqualTo(Kind.NONE);
        assertThat(List.of(chain, hint, none))
                .allSatisfy(p -> assertThat(p.suggestions()).isEmpty());
        assertThat(planOf(plans, Exercise.CADEIRA_FLEXORA).newMachine().suggestions())
                .isEmpty();
    }
}
