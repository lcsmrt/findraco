package com.lcs.daruma.character.model;

/**
 * The set a ruler lift's estimate came from: its total load and reps. For barra fixa {@code kg} is the load added to
 * the body and {@code bodyweight} is set, so no figure Lucas did not lift is ever shown.
 */
public record SourceSet(double kg, int reps, boolean bodyweight) {}
