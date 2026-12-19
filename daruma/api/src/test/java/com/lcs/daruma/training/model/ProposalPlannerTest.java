package com.lcs.daruma.training.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.character.model.SetInput;
import com.lcs.daruma.character.model.WorkoutInput;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProposalPlannerTest {

    private static final String BERNAL = "Bernal Espaço Fitness";
    private static final String BULK = "Bulk Fit";

    /** A set whose load is {@code kg} added to a base of 5 on Bernal's machines (30) and 4 elsewhere. */
    private static SetInput set(Exercise exercise, long machineId, double kg, int sets, int reps) {
        double base = machineId == 30 ? 5 : 4;
        return new SetInput(exercise, base, kg, sets, reps, machineId, exercise.displayName(), false);
    }

    private static SetInput warmup(Exercise exercise, long machineId, double kg, int sets, int reps) {
        double base = machineId == 30 ? 5 : 4;
        return new SetInput(exercise, base, kg, sets, reps, machineId, exercise.displayName(), false, true);
    }

    private static WorkoutInput session(String key, String day, String gym, SetInput... sets) {
        return new WorkoutInput(
                key,
                LocalDate.parse(day),
                gym,
                60,
                7,
                List.of(sets),
                LocalDate.parse(day).atTime(12, 0));
    }

    @Test
    void proposesWorkingLoadsOfTheLastOtherMachineAndThisOne() {
        Exercise extensora = Exercise.CADEIRA_EXTENSORA;
        List<WorkoutInput> before = List.of(
                session("old", "2026-10-20", BERNAL, set(extensora, 30, 15, 3, 12)),
                session(
                        "last",
                        "2026-11-20",
                        BERNAL,
                        set(extensora, 30, 17.5, 1, 10),
                        set(extensora, 30, 27.5, 1, 8),
                        set(extensora, 30, 20, 1, 10),
                        set(extensora, 30, 20, 1, 10)));
        WorkoutInput saved = session("now", "2026-12-01", BULK, set(extensora, 31, 15, 3, 10));

        assertThat(ProposalPlanner.proposals(saved, before))
                .containsExactly(new EquivalenceProposal(
                        extensora, 30, "Cadeira extensora", BERNAL, 25, 10, 31, "Cadeira extensora", BULK, 19, 10));
    }

    @Test
    void warmUpsAreLeftOutOfProposals() {
        Exercise extensora = Exercise.CADEIRA_EXTENSORA;
        List<WorkoutInput> onlyWarmUpBefore =
                List.of(session("b", "2026-11-20", BERNAL, warmup(extensora, 30, 10, 1, 15)));
        WorkoutInput working = session("now", "2026-12-01", BULK, set(extensora, 31, 15, 3, 10));
        List<WorkoutInput> workingBefore = List.of(session("b", "2026-11-20", BERNAL, set(extensora, 30, 20, 3, 10)));
        WorkoutInput onlyWarmUpNow = session("now", "2026-12-01", BULK, warmup(extensora, 31, 10, 1, 15));

        assertThat(ProposalPlanner.proposals(working, onlyWarmUpBefore)).isEmpty();
        assertThat(ProposalPlanner.proposals(onlyWarmUpNow, workingBefore)).isEmpty();
        assertThat(ProposalPlanner.proposals(working, workingBefore)).hasSize(1);
    }

    @Test
    void noProposalOnAMachineAlreadyUsed() {
        Exercise extensora = Exercise.CADEIRA_EXTENSORA;
        List<WorkoutInput> before = List.of(
                session("a", "2026-11-01", BULK, set(extensora, 31, 15, 3, 10)),
                session("b", "2026-11-20", BERNAL, set(extensora, 30, 20, 3, 10)));
        WorkoutInput saved = session("now", "2026-12-01", BULK, set(extensora, 31, 15, 3, 10));

        assertThat(ProposalPlanner.proposals(saved, before)).isEmpty();
    }

    @Test
    void noProposalForDumbbellBarbellOrBodyweight() {
        List<WorkoutInput> before = List.of(session(
                "b",
                "2026-11-20",
                BERNAL,
                set(Exercise.ROSCA_MARTELO, 40, 14, 3, 10),
                set(Exercise.REMADA_CURVADA_BARRA, 42, 40, 3, 10),
                set(Exercise.BARRA_FIXA, 44, 0, 3, 8)));
        WorkoutInput saved = session(
                "now",
                "2026-12-01",
                BULK,
                set(Exercise.ROSCA_MARTELO, 41, 12, 3, 10),
                set(Exercise.REMADA_CURVADA_BARRA, 43, 30, 3, 10),
                set(Exercise.BARRA_FIXA, 45, 0, 3, 8));

        assertThat(ProposalPlanner.proposals(saved, before)).isEmpty();
    }
}
