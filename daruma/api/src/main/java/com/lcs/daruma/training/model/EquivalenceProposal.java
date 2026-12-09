package com.lcs.daruma.training.model;

/**
 * "<A> kg x<repsA> em <machineA> (<gymA>) ≈ <B> kg x<repsB> aqui": the working load of the most recent session on
 * another machine (A) against the one just recorded on a machine used for the first time (B), both total kg.
 */
public record EquivalenceProposal(
        Exercise exercise,
        long machineAId,
        String machineA,
        String gymA,
        double loadAKg,
        int repsA,
        long machineBId,
        String machineB,
        String gymB,
        double loadBKg,
        int repsB) {}
