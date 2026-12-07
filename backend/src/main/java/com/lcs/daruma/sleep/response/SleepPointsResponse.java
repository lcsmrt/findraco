package com.lcs.daruma.sleep.response;

/** The three points of a night and their sum; regularity is only possible with enough nights around it. */
public record SleepPointsResponse(boolean duration, boolean timing, boolean regularity, int total) {}
