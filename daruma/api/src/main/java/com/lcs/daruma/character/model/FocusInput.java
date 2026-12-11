package com.lcs.daruma.character.model;

import java.time.Instant;
import java.time.LocalDate;

/** The player chose ({@code add}) or released a focus habit; {@code day} is the game day it happened on. */
public record FocusInput(Habit habit, boolean add, Instant recordedAt, LocalDate day) {}
