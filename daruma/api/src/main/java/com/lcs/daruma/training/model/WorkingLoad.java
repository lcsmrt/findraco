package com.lcs.daruma.training.model;

import com.lcs.daruma.character.model.SetInput;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * The load a session of one exercise on one machine was worked at: the total kg done in the most sets (the heavier on a
 * tie), with the reps done most at that load (the higher on a tie). Bilateral sets only: a per-side load does not
 * compare with a bilateral one (TRR-05 AC1).
 */
public record WorkingLoad(double totalKg, int reps) {

    public static Optional<WorkingLoad> of(List<SetInput> sets) {
        Map<Double, Integer> setsPerLoad = new TreeMap<>();
        for (SetInput set : sets) {
            if (!set.unilateral()) {
                setsPerLoad.merge(set.totalKg(), set.sets(), Integer::sum);
            }
        }
        Double load = mostDone(setsPerLoad);
        if (load == null) {
            return Optional.empty();
        }
        Map<Integer, Integer> setsPerReps = new TreeMap<>();
        for (SetInput set : sets) {
            if (!set.unilateral() && set.totalKg() == load) {
                setsPerReps.merge(set.reps(), set.sets(), Integer::sum);
            }
        }
        Integer reps = mostDone(setsPerReps);
        return Optional.of(new WorkingLoad(load, reps == null ? 0 : reps));
    }

    /** The key with the highest count; ascending keys make the last of the tied the highest. */
    private static <K> K mostDone(Map<K, Integer> counts) {
        K best = null;
        int most = 0;
        for (Map.Entry<K, Integer> entry : counts.entrySet()) {
            if (entry.getValue() >= most) {
                most = entry.getValue();
                best = entry.getKey();
            }
        }
        return best;
    }
}
