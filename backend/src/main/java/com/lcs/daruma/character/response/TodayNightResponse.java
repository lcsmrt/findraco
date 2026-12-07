package com.lcs.daruma.character.response;

import java.time.LocalDate;

/** A night with its points and whether it was good. */
public record TodayNightResponse(LocalDate night, int points, boolean good) {}
