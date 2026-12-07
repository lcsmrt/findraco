package com.lcs.daruma.character.response;

import org.jspecify.annotations.Nullable;

/** The night that ended before today, whether a check-in is in, and the sessions and pages of today. */
public record TodayResponse(@Nullable TodayNightResponse night, boolean checkin, int workouts, int pages) {}
