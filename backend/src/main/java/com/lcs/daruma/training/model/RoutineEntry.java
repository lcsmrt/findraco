package com.lcs.daruma.training.model;

/** One exercise of a routine as told: the exercise (catalog code or Portuguese name) and its target sets and reps. */
public record RoutineEntry(String exercise, int targetSets, int targetReps) {}
