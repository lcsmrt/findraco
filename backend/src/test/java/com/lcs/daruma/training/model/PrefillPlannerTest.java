package com.lcs.daruma.training.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.character.model.SetInput;
import com.lcs.daruma.character.model.WorkoutInput;
import com.lcs.daruma.training.model.PrefillPlanner.ExercisePlan;
import com.lcs.daruma.training.model.PrefillPlanner.Kind;
import com.lcs.daruma.training.model.PrefillPlanner.Prefill;
import com.lcs.daruma.training.model.PrefillPlanner.PrefillSet;
import java.time.LocalDate;
import java.util.List;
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
        return new WorkoutInput("w-" + day + at.id(), LocalDate.parse(day), at.gym(), 60, 7, List.of(sets));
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
                planOf(PrefillPlanner.plan(BERNAL, List.of(flexora), history, List.of()), Exercise.CADEIRA_FLEXORA),
                flexora);

        assertThat(prefill.kind()).isEqualTo(Kind.OWN);
        assertThat(prefill.sets())
                .containsExactly(
                        new PrefillSet(42.5, 10, false),
                        new PrefillSet(42.5, 10, false),
                        new PrefillSet(20.0, 8, true));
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

        ExercisePlan plan = planOf(
                PrefillPlanner.plan(BERNAL, List.of(cadeira, mesa, elsewhere), history, List.of()),
                Exercise.CADEIRA_FLEXORA);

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
                planOf(
                        PrefillPlanner.plan(BULK, List.of(bernal, bulk), history, equivalences),
                        Exercise.CADEIRA_EXTENSORA),
                bulk);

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

        Prefill prefill = prefillOf(
                planOf(PrefillPlanner.plan(BULK, List.of(bernal, bulk), history, List.of()), Exercise.ROSCA_MARTELO),
                bulk);

        assertThat(prefill.kind()).isEqualTo(Kind.CARRY);
        assertThat(prefill.sets()).containsExactly(new PrefillSet(14.0, 10, false), new PrefillSet(14.0, 10, false));
    }

    @Test
    void noChainLeavesLoadEmptyWithTheLastTimeHint() {
        Machine bernal = machine(50, BERNAL, Exercise.CADEIRA_FLEXORA, "Cadeira flexora");
        Machine bulk = machine(51, BULK, Exercise.CADEIRA_FLEXORA, "Flexora");
        List<WorkoutInput> history = List.of(session("2026-11-08", bernal, set(bernal, 40, 3, 10, false)));

        List<ExercisePlan> plans = PrefillPlanner.plan(BULK, List.of(bernal, bulk), history, List.of());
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
}
