package com.lcs.daruma.training.response;

import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** The routine planned for a day, none when the day is cleared. */
public record DayPlanResponse(LocalDate day, @Nullable String routine) {}
