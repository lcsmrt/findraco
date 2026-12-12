package com.lcs.daruma.character.model;

import java.time.LocalTime;
import org.jspecify.annotations.Nullable;

/** Where a habit's block sits on every day it is planned, and how long it lasts when the player set that. */
public record HabitTime(LocalTime start, @Nullable Integer durationMinutes) {}
