package com.lcs.daruma.sleep.response;

import java.time.LocalDate;

/** The Sono week a recorded night counts in: how many nights count against the target, and whether the week is good. */
public record SleepWeekResponse(LocalDate weekStart, int done, int target, boolean good) {}
