package com.lcs.daruma.training.response;

/** An exercise of a routine with its target sets and reps. */
public record RoutineItemResponse(String exercise, int targetSets, int targetReps) {}
