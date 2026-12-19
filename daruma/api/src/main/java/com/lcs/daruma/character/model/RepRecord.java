package com.lcs.daruma.character.model;

import java.time.LocalDate;

/** The heaviest load done for a number of reps, as told (the added load for a bodyweight exercise), first on {@code day}. */
public record RepRecord(int reps, double kg, LocalDate day) {}
