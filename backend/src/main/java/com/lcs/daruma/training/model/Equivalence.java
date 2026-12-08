package com.lcs.daruma.training.model;

/**
 * Two machines of one exercise that took the same effort: {@code loadAKg} (total kg, base included) for {@code repsA}
 * reps on A felt like {@code loadBKg} for {@code repsB} on B. A is always the lower id.
 */
public record Equivalence(long machineAId, double loadAKg, int repsA, long machineBId, double loadBKg, int repsB) {}
