package com.lcs.daruma.training.model;

import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** The routine planned for a day; no routine clears the day. */
public record DayPlanEntry(LocalDate day, @Nullable String routineCode) {}
