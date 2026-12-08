package com.lcs.daruma.training.response;

import com.lcs.daruma.training.model.EquivalenceProposal;

/**
 * A de-para to confirm after a save: {@code loadA} kg for {@code repsA} on the machine last used elsewhere against
 * {@code loadB} kg for {@code repsB} on the one just used for the first time, both total kg (base included).
 */
public record EquivalenceProposalResponse(
        String exercise,
        long fromMachineId,
        String fromMachine,
        String fromGym,
        double loadA,
        int repsA,
        long toMachineId,
        String toMachine,
        double loadB,
        int repsB) {

    public static EquivalenceProposalResponse of(EquivalenceProposal proposal) {
        return new EquivalenceProposalResponse(
                proposal.exercise().displayName(),
                proposal.machineAId(),
                proposal.machineA(),
                proposal.gymA(),
                proposal.loadAKg(),
                proposal.repsA(),
                proposal.machineBId(),
                proposal.machineB(),
                proposal.loadBKg(),
                proposal.repsB());
    }
}
