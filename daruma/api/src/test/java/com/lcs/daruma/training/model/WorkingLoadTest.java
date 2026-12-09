package com.lcs.daruma.training.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.character.model.SetInput;
import java.util.List;
import org.junit.jupiter.api.Test;

class WorkingLoadTest {

    private static SetInput set(double totalKg, int sets, int reps) {
        return new SetInput(Exercise.CADEIRA_EXTENSORA, 0, totalKg, sets, reps, 1, "Cadeira extensora", false);
    }

    private static SetInput unilateral(double totalKg, int sets, int reps) {
        return new SetInput(Exercise.CADEIRA_EXTENSORA, 0, totalKg, sets, reps, 1, "Cadeira extensora", true);
    }

    @Test
    void theLoadDoneInTheMostSetsWithItsRepsIsTheWorkingLoad() {
        assertThat(WorkingLoad.of(List.of(set(17.5, 1, 10), set(27.5, 1, 8), set(20, 1, 10), set(20, 1, 10))))
                .contains(new WorkingLoad(20, 10));
    }

    @Test
    void setsCountsTheEntryAsManySets() {
        assertThat(WorkingLoad.of(List.of(set(15, 3, 10), set(17.5, 2, 8)))).contains(new WorkingLoad(15, 10));
    }

    @Test
    void theHeavierLoadWinsATieOfSets() {
        assertThat(WorkingLoad.of(List.of(set(30, 2, 10), set(40, 2, 8)))).contains(new WorkingLoad(40, 8));
    }

    @Test
    void theHigherRepsWinATieAtTheWorkingLoad() {
        assertThat(WorkingLoad.of(
                        List.of(set(20, 1, 8), set(20, 1, 10), set(20, 1, 12), set(20, 1, 10), set(20, 1, 8))))
                .contains(new WorkingLoad(20, 10));
        assertThat(WorkingLoad.of(List.of(set(20, 2, 8), set(20, 2, 12)))).contains(new WorkingLoad(20, 12));
    }

    @Test
    void unilateralSetsAreLeftOutAndNoBilateralSetGivesNone() {
        assertThat(WorkingLoad.of(List.of(unilateral(40, 3, 8), set(20, 1, 10))))
                .contains(new WorkingLoad(20, 10));
        assertThat(WorkingLoad.of(List.of(unilateral(40, 3, 8)))).isEmpty();
        assertThat(WorkingLoad.of(List.of())).isEmpty();
    }
}
