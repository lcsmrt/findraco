package com.lcs.daruma.training.response;

import com.lcs.daruma.training.model.Equivalence;
import com.lcs.daruma.training.model.Machine;
import java.util.Map;

/**
 * A stored de-para between two machines of one exercise: {@code loadA} kg for {@code repsA} reps on A took the same
 * effort as {@code loadB} kg for {@code repsB} on B, both total kg (base included).
 */
public record EquivalenceResponse(
        String exercise,
        long machineAId,
        String machineA,
        String gymA,
        double loadA,
        int repsA,
        long machineBId,
        String machineB,
        String gymB,
        double loadB,
        int repsB) {

    public static EquivalenceResponse of(Equivalence equivalence, Map<Long, Machine> machines) {
        Machine a = machines.get(equivalence.machineAId());
        Machine b = machines.get(equivalence.machineBId());
        return new EquivalenceResponse(
                a.exercise().displayName(),
                a.id(),
                a.name(),
                a.gym(),
                equivalence.loadAKg(),
                equivalence.repsA(),
                b.id(),
                b.name(),
                b.gym(),
                equivalence.loadBKg(),
                equivalence.repsB());
    }
}
