package com.lcs.daruma.training.model;

/** One set entry as told: the exercise (catalog code or Portuguese name), the load added to the base and the sets x reps. */
public record WorkoutSetEntry(String exercise, double addedKg, int sets, int reps) {}
